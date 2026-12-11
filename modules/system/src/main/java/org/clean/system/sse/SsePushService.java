package org.clean.system.sse;

import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SSE 实时推送服务（集群版：Redis Pub/Sub 广播扇出）。
 *
 * <p>推送链路：{@link #pushToUser} / {@link #pushToAll} → 发布到 Redis 频道 {@link #CHANNEL} →
 * 所有实例（含发布者自己）经订阅收到后，各自投递给本实例持有的连接。
 * 这样"谁触发推送"与"用户连在哪个实例"彻底解耦，多实例部署不会丢实时消息。
 *
 * <p>可靠性：消息本体已落库（消息中心），推送是尽力而为；Redis 不可用时
 * 降级为本机直接投递，单实例场景仍可实时到达。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SsePushService {

    /** 广播频道名 */
    public static final String CHANNEL = "sse:push";

    /** 连接保活间隔（毫秒）：定时发送注释帧，探测死连接并防止代理层超时断开 */
    private static final long HEARTBEAT_MS = 30_000;

    private final StringRedisTemplate stringRedisTemplate;

    /** userId -> 该用户当前打开的所有 SSE 连接（支持多标签页） */
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    /**
     * 注册连接（用户登录后前端 EventSource 建立）
     */
    public Long add(Long userId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>());
        list.add(emitter);
        log.debug("SSE 连接建立：userId={}，当前连接数={}", userId, list.size());

        emitter.onCompletion(() -> remove(userId, emitter));
        emitter.onTimeout(() -> remove(userId, emitter));
        emitter.onError(e -> remove(userId, emitter));
        return userId;
    }

    private void remove(Long userId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(userId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) {
                emitters.remove(userId);
            }
        }
    }

    /**
     * 向指定用户推送事件（经 Redis 广播，跨实例可达）
     */
    public void pushToUser(Long userId, String eventName, Object data) {
        Map<String, Object> message = new HashMap<>(4);
        message.put("scope", "user");
        message.put("userId", userId);
        message.put("event", eventName);
        message.put("data", data);
        publish(message);
    }

    /**
     * 向所有在线用户广播（经 Redis 广播，跨实例可达）
     */
    public void pushToAll(String eventName, Object data) {
        Map<String, Object> message = new HashMap<>(3);
        message.put("scope", "all");
        message.put("event", eventName);
        message.put("data", data);
        publish(message);
    }

    /**
     * 发布到 Redis 频道；发布失败（Redis 不可用）时降级为本机投递，
     * 保证单实例场景下推送不因 Redis 抖动而完全失效。
     */
    private void publish(Map<String, Object> message) {
        try {
            stringRedisTemplate.convertAndSend(CHANNEL, JSON.toJSONString(message));
        } catch (Exception e) {
            log.warn("SSE 广播发布失败，降级为本机投递: {}", e.getMessage());
            deliverLocally(message);
        }
    }

    /**
     * 投递到本实例持有的连接。
     * <p>由 Redis 订阅者调用（本实例或其他实例发布的广播消息都会到达这里）；
     * 本实例没有该用户的连接时静默忽略。
     */
    @SuppressWarnings("unchecked")
    public void deliverLocally(Map<String, Object> message) {
        if (message == null) {
            return;
        }
        String scope = String.valueOf(message.get("scope"));
        String event = message.get("event") == null ? "message" : String.valueOf(message.get("event"));
        Object data = message.get("data");

        if ("all".equals(scope)) {
            for (Long userId : emitters.keySet()) {
                send(userId, event, data);
            }
        } else if ("user".equals(scope)) {
            Object userId = message.get("userId");
            if (userId instanceof Number number) {
                send(number.longValue(), event, data);
            }
        }
    }

    private void send(Long userId, String eventName, Object data) {
        List<SseEmitter> list = emitters.get(userId);
        if (list == null || list.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (Exception e) {
                log.debug("SSE 推送失败，移除失效连接：userId={}", userId);
                remove(userId, emitter);
            }
        }
    }

    /**
     * 关闭指定用户的全部 SSE 连接（强制下线 / 退出登录时调用）。
     *
     * <p>必要性：SSE 的 token 只在建连时校验，连接建立后不再复查；
     * 若不主动关闭，被强退的用户在已打开的页面上仍会继续收到推送。
     * complete() 会让客户端读到流结束并触发浏览器重连，
     * 而重连请求携带的 token 已失效（401 / 非 event-stream 响应），
     * 按 EventSource 规范连接将永久失败，不会形成重试风暴。
     *
     * @return 实际关闭的连接数
     */
    public int closeUser(Long userId) {
        List<SseEmitter> list = emitters.remove(userId);
        if (list == null || list.isEmpty()) {
            return 0;
        }
        for (SseEmitter emitter : list) {
            try {
                emitter.complete();
            } catch (Exception e) {
                log.debug("关闭 SSE 连接失败：userId={}", userId);
            }
        }
        log.info("已关闭用户 SSE 连接：userId={}, 连接数={}", userId, list.size());
        return list.size();
    }

    /**
     * 心跳：定时发送注释帧，触发写失败时清理死连接
     */
    @Scheduled(fixedDelay = HEARTBEAT_MS)
    public void heartbeat() {
        emitters.forEach((userId, list) -> list.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (Exception e) {
                remove(userId, emitter);
            }
        }));
    }
}
