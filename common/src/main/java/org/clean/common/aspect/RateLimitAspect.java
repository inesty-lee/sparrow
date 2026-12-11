package org.clean.common.aspect;

import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.clean.common.annotation.RateLimit;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;

/**
 * 接口限流切面：Redis 固定窗口计数
 */
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private static final String KEY_PREFIX = "rate_limit:";

    private final StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String name = rateLimit.name().isEmpty()
                ? joinPoint.getSignature().toLongString()
                : rateLimit.name();
        String caller = resolveCaller(rateLimit.type());

        String key = KEY_PREFIX + name + ":" + caller;
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            stringRedisTemplate.expire(key, Duration.ofSeconds(rateLimit.period()));
        }
        if (count != null && count > rateLimit.limit()) {
            throw new BusinessException(rateLimit.message());
        }
        return joinPoint.proceed();
    }

    private String resolveCaller(RateLimit.LimitType type) {
        switch (type) {
            case GLOBAL:
                return "global";
            case USER:
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    return "user:" + user.getUserId();
                }
                // 未登录退化为 IP 限流
                return "ip:" + getClientIp();
            case IP:
            default:
                return "ip:" + getClientIp();
        }
    }

    private String getClientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return JakartaServletUtil.getClientIP(attrs.getRequest());
        }
        // 非 HTTP 场景（定时任务等）不做区分
        return "unknown";
    }
}
