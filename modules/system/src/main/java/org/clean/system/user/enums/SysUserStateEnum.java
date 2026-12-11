package org.clean.system.user.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.clean.common.enums.BaseEnum;

@Getter
@RequiredArgsConstructor
public enum SysUserStateEnum implements BaseEnum {

    DISABLE(0, "禁用"),
    ENABLE(1, "正常");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

}
