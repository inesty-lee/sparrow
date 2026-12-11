package org.clean.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommonStatusEnum implements BaseEnum {

    ENABLE(1, "正常"),
    DISABLE(0, "异常");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;
}
