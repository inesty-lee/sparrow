package org.clean.system.dept.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.clean.common.enums.BaseEnum;

@Getter
@RequiredArgsConstructor
public enum DeptLevelEnum implements BaseEnum {

    HEADQUARTERS(1, "总部"),
    CENTER(2, "中心"),
    DEPARTMENT(3, "部门"),
    GROUP(4, "小组");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

}
