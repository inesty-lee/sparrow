package org.clean.common.secure;

import lombok.Getter;
import org.clean.common.exception.BusinessException;

/**
 * 客户端类型（登录端）
 */
@Getter
public enum ClientType {
    
    /**
     * 管理后台
     */
    ADMIN("admin", "管理后台"),
    
    /**
     * 移动端
     */
    MOBILE("mobile", "移动端"),
    
    /**
     * PC门户
     */
    PORTAL("portal", "PC门户"),
    
    /**
     * 小程序
     */
    MINI_APP("mini-app", "小程序");
    
    private final String code;
    private final String desc;
    
    ClientType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    /**
     * 根据code获取客户端类型
     */
    public static ClientType fromCode(String code) {
        for (ClientType type : values()) {
            if (type.getCode().equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new BusinessException("不支持的客户端类型：" + code);
    }
}
