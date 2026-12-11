package org.clean.common.log;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 日志类型枚举
 */
@Getter
@RequiredArgsConstructor
public enum LogType {

    /**
     * 操作日志
     */
    OPERATE("0", "操作日志"),

    /**
     * 登录日志
     */
    LOGIN("1", "登录日志");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     */
    public static LogType getByCode(String code) {
        for (LogType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return OPERATE;
    }
}
