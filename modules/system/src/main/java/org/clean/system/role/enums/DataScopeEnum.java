package org.clean.system.role.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.clean.common.enums.BaseEnum;

/**
 * 数据权限范围枚举
 */
@Getter
@RequiredArgsConstructor
public enum DataScopeEnum implements BaseEnum {

    ALL(1, "全部数据"),
    DEPT(2, "本部门数据"),
    DEPT_AND_CHILD(3, "本部门及下级数据"),
    SELF(4, "仅本人数据"),
    CUSTOM(5, "自定义");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    public static DataScopeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DataScopeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }
}
