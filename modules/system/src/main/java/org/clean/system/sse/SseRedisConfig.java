package org.clean.system.sse;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * SSE 广播订阅配置：每个实例订阅 {@link SsePushService#CHANNEL}，
 * 收到（无论哪个实例发布的）消息后投递给本实例持有的 SSE 连接。
 */
@Slf4j
@Configuration
public class SseRedisConfig {

    @Bean
    public RedisMessageListenerContainer sseBroadcastListenerContainer(RedisConnectionFactory connectionFactory,
                                                                       SsePushService ssePushService) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener((message, pattern) -> {
            try {
                String body = new String(message.getBody(), StandardCharsets.UTF_8);
                @SuppressWarnings("unchecked")
                Map<String, Object> payload = JSON.parseObject(body, Map.class);
                ssePushService.deliverLocally(payload);
            } catch (Exception e) {
                log.warn("SSE 广播消息解析失败: {}", e.getMessage());
            }
        }, new ChannelTopic(SsePushService.CHANNEL));
        log.info("SSE 广播订阅已启动，频道: {}", SsePushService.CHANNEL);
        return container;
    }
}
