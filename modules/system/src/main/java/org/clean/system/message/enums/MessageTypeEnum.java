package org.clean.system.message.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum {
    
    SYSTEM(1, "系统通知"),
    BUSINESS(2, "业务消息"),
    TODO(3, "待办事项");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;
}
