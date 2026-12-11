package org.clean.system.auth.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.system.auth.vo.CaptchaVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.awt.Color;
import java.time.Duration;

/**
 * 图形验证码服务（hutool 生成 + Redis 存储，一次性使用）
 */
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private static final String KEY_PREFIX = "captcha:";
    private static final Duration EXPIRE = Duration.ofMinutes(2);

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 生成验证码
     */
    public CaptchaVO create() {
        // 尺寸与前端展示框一致（132x52），避免缩放变形；浅灰底+少量干扰线，视觉更干净
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(132, 52, 4, 10);
        captcha.setBackground(new Color(0xF7, 0xF8, 0xFA));
        String captchaId = IdUtil.fastSimpleUUID();
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + captchaId, captcha.getCode(), EXPIRE);

        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setImageBase64(captcha.getImageBase64Data());
        return vo;
    }

    /**
     * 校验验证码（一次性，无论对错立即失效）
     */
    public void verify(String captchaId, String captchaCode) {
        if (!StringUtils.hasText(captchaId) || !StringUtils.hasText(captchaCode)) {
            throw new BusinessException("请输入验证码");
        }
        String key = KEY_PREFIX + captchaId;
        String cached = stringRedisTemplate.opsForValue().get(key);
        stringRedisTemplate.delete(key);
        if (cached == null) {
            throw new BusinessException("验证码已过期，请刷新后重试");
        }
        if (!cached.equalsIgnoreCase(captchaCode)) {
            throw new BusinessException("验证码错误");
        }
    }
}
