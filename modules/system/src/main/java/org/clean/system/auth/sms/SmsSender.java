package org.clean.system.auth.sms;

/**
 * 短信发送接口
 * 脚手架默认提供 LogSmsSender（仅记录日志），
 * 对接真实短信网关时实现本接口并注册为 Spring Bean 即可替换。
 */
public interface SmsSender {

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     */
    void send(String phone, String code);
}
