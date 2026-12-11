package org.clean.system.dept.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.clean.common.enums.BaseEnum;

@Getter
@RequiredArgsConstructor
public enum DeptTypeEnum implements BaseEnum {

    ADMINISTRATIVE(1, "行政"),
    BUSINESS(2, "业务"),
    PROJECT(3, "项目"),
    BRANCH(4, "分公司"),
    SUBSIDIARY(5, "子公司");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

}
