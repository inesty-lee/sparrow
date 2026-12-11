package org.clean.system.auth.service;

import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.system.sms.service.SmsSendService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 短信验证码服务
 * 防轰炸策略：同一手机号 60 秒内不可重发、每日上限 10 条，验证码 5 分钟有效、一次性使用
 */
@Service
@RequiredArgsConstructor
public class SmsCodeService {

    private static final String CODE_KEY = "sms:code:";
    private static final String RESEND_KEY = "sms:resend:";
    private static final String DAY_COUNT_KEY = "sms:day:";
    private static final Duration CODE_EXPIRE = Duration.ofMinutes(5);
    private static final Duration RESEND_INTERVAL = Duration.ofSeconds(60);
    private static final int DAILY_LIMIT = 10;

    private final StringRedisTemplate stringRedisTemplate;
    private final SmsSendService smsSendService;

    /**
     * 发送登录验证码
     */
    public void sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请输入正确的手机号");
        }

        // 60 秒重发间隔
        Boolean first = stringRedisTemplate.opsForValue()
                .setIfAbsent(RESEND_KEY + phone, "1", RESEND_INTERVAL);
        if (Boolean.FALSE.equals(first)) {
            throw new BusinessException("发送太频繁，请 1 分钟后再试");
        }

        // 每日上限
        String dayKey = DAY_COUNT_KEY + phone + ":" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Long count = stringRedisTemplate.opsForValue().increment(dayKey);
        if (count != null && count == 1) {
            stringRedisTemplate.expire(dayKey, Duration.ofHours(24));
        }
        if (count != null && count > DAILY_LIMIT) {
            throw new BusinessException("今日验证码发送次数已达上限");
        }

        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        stringRedisTemplate.opsForValue().set(CODE_KEY + phone, code, CODE_EXPIRE);
        try {
            smsSendService.send("LOGIN_CODE", phone, Map.of("code", code));
        } catch (RuntimeException e) {
            // 发送失败时不保留无效验证码，并允许用户立即重试
            stringRedisTemplate.delete(CODE_KEY + phone);
            stringRedisTemplate.delete(RESEND_KEY + phone);
            throw e;
        }
    }

    /**
     * 校验验证码（一次性，无论对错立即失效）
     */
    public void verifyCode(String phone, String code) {
        if (phone == null || code == null || code.isBlank()) {
            throw new BusinessException("请输入短信验证码");
        }
        String key = CODE_KEY + phone;
        String cached = stringRedisTemplate.opsForValue().get(key);
        stringRedisTemplate.delete(key);
        if (cached == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!cached.equals(code)) {
            throw new BusinessException("短信验证码错误");
        }
    }
}
