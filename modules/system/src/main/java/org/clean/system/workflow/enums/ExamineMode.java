package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

/**
 * 多人审批方式（对应 scWorkflow 前端 examineMode）
 */
@Getter
@AllArgsConstructor
public enum ExamineMode implements BaseEnum {

    SEQUENTIAL(1, "依次审批"),
    COUNTERSIGN(2, "会签"),
    OR_SIGN(3, "或签");

    @EnumValue
    private final Integer code;
    private final String desc;
}
