package org.clean.common.aspect;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.clean.common.annotation.RepeatSubmit;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;

/**
 * 防重复提交切面：以 调用方 + URI + 参数摘要 为键做 Redis SETNX
 */
@Aspect
@Component
@RequiredArgsConstructor
public class RepeatSubmitAspect {

    private static final String KEY_PREFIX = "repeat_submit:";

    private final StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(repeatSubmit)")
    public Object around(ProceedingJoinPoint joinPoint, RepeatSubmit repeatSubmit) throws Throwable {
        String identity = resolveIdentity();
        String paramsDigest = SecureUtil.md5(JSON.toJSONString(joinPoint.getArgs()));
        String uri = resolveUri();

        String key = KEY_PREFIX + identity + ":" + uri + ":" + paramsDigest;
        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", Duration.ofSeconds(repeatSubmit.interval()));
        if (Boolean.FALSE.equals(acquired)) {
            throw new BusinessException(repeatSubmit.message());
        }
        return joinPoint.proceed();
    }

    private String resolveIdentity() {
        SessionUser user = AuthContextHolder.getUser();
        if (user != null) {
            return "user:" + user.getUserId();
        }
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return "ip:" + JakartaServletUtil.getClientIP(attrs.getRequest());
        }
        return "unknown";
    }

    private String resolveUri() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest().getRequestURI();
        }
        return "none";
    }
}
