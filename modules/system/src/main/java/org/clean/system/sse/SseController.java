package org.clean.system.sse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE 订阅端点。
 *
 * <p>EventSource 无法携带自定义请求头，token 通过请求参数传递
 * （Sa-Token 默认会从与 token-name 同名的请求参数中读取）：
 * GET /sse/subscribe?Authorization=Bearer {token}
 */
@Slf4j
@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SsePushService ssePushService;

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        SessionUser user = AuthContextHolder.getUser();
        if (user == null) {
            throw new org.clean.common.exception.BusinessException("请先登录");
        }

        // 0 = 不超时，断线由前端 EventSource 自动重连
        SseEmitter emitter = new SseEmitter(0L);
        ssePushService.add(user.getUserId(), emitter);

        try {
            emitter.send(SseEmitter.event().name("connected").data("connected"));
        } catch (Exception e) {
            log.error("SSE 初始事件发送失败", e);
        }
        return emitter;
    }

    @GetMapping("/ping")
    public R<String> ping() {
        return R.ok("pong");
    }
}
