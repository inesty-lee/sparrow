package org.clean.common.secure;

import lombok.Getter;

/**
 * 认证域：按身份/权限模型隔离，而不是按业务前端隔离。
 */
@Getter
public enum AuthRealm {

    /** 管理后台，沿用默认 Authorization 头 */
    ADMIN("admin", "管理端", "Authorization", "login"),

    /** 商家/员工端 */
    B("b", "商家端", "Authorization-B", "b"),

    /** 消费者端（H5、小程序、APP） */
    C("c", "消费者端", "Authorization-C", "c"),

    /** 公开接口，无需登录 */
    OPEN("open", "公开接口", null, "open");

    private final String code;
    private final String desc;
    private final String tokenName;
    private final String loginType;

    AuthRealm(String code, String desc, String tokenName, String loginType) {
        this.code = code;
        this.desc = desc;
        this.tokenName = tokenName;
        this.loginType = loginType;
    }

    public static AuthRealm fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AuthRealm realm : values()) {
            if (realm.code.equalsIgnoreCase(code)) {
                return realm;
            }
        }
        return null;
    }

    /**
     * Sa-Token 的 loginType 反查认证域，默认 StpLogic 的 loginType 为 login。
     */
    public static AuthRealm fromLoginType(String loginType) {
        for (AuthRealm realm : values()) {
            if (realm.loginType.equalsIgnoreCase(loginType)) {
                return realm;
            }
        }
        return ADMIN;
    }
}
