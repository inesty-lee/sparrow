package org.clean.common.secure;

import org.clean.common.exception.BusinessException;

/**
 * 登录方式类型
 */
public enum LoginType {
    
    /**
     * 账号密码登录
     */
    USERNAME_PASSWORD("username_password", "账号密码登录"),
    
    /**
     * 手机号验证码登录
     */
    PHONE_SMS("phone_sms", "手机号验证码登录"),
    
    /**
     * 邮箱验证码登录
     */
    EMAIL_CODE("email_code", "邮箱验证码登录"),

    /**
     * 微信小程序登录
     */
    WECHAT_MINI_PROGRAM("wechat_mini_program", "微信小程序登录"),

    /**
     * 微信公众号登录
     */
    WECHAT_MP("wechat_mp", "微信公众号登录"),

    /**
     * 微信 App 登录
     */
    WECHAT_APP("wechat_app", "微信App登录");
    
    private final String code;
    private final String desc;
    
    LoginType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }

    public static LoginType parseLoginType(String loginTypeStr) {
        for (LoginType type : values()) {
            if (type.code.equalsIgnoreCase(loginTypeStr) || type.name().equalsIgnoreCase(loginTypeStr)) {
                return type;
            }
        }
        throw new BusinessException("不支持此登录方式：" + loginTypeStr);
    }
}
