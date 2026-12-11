package org.clean.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DataDeleteEnum implements BaseEnum {

    NO(0, "正常"),
    YES(1, "删除");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;
}
