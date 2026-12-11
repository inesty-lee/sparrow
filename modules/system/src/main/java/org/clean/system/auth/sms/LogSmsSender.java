package org.clean.system.auth.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 默认短信发送实现：仅打印日志（开发/演示用）
 * 生产环境请实现 SmsSender 接口对接真实短信网关（阿里云/腾讯云等）并注册为 Bean
 */
@Slf4j
@Component
public class LogSmsSender implements SmsSender {

    @Override
    public void send(String phone, String code) {
        log.info("【短信模拟】向 {} 发送登录验证码: {}（当前为 LogSmsSender，生产环境请对接真实短信网关）", phone, code);
    }
}
