package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

/**
 * 审批动作
 */
@Getter
@AllArgsConstructor
public enum ApprovalAction implements BaseEnum {

    APPROVE(1, "通过"),
    REJECT(2, "拒绝"),
    ROLLBACK(3, "回退"),
    TRANSFER(4, "转交");

    @EnumValue
    private final Integer code;
    private final String desc;
}
