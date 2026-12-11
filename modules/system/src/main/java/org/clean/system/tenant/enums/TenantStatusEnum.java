package org.clean.system.tenant.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.clean.common.enums.BaseEnum;

@Getter
@RequiredArgsConstructor
public enum TenantStatusEnum implements BaseEnum {

    DISABLE(0, "禁用"),
    ENABLE(1, "启用");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

}
