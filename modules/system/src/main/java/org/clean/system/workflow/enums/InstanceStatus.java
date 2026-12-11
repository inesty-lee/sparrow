package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

/**
 * 流程实例状态
 */
@Getter
@AllArgsConstructor
public enum InstanceStatus implements BaseEnum {

    PENDING(0, "审批中"),
    APPROVED(1, "审批通过"),
    REJECTED(2, "审批驳回"),
    CANCELLED(3, "已作废");

    @EnumValue
    private final Integer code;
    private final String desc;
}
