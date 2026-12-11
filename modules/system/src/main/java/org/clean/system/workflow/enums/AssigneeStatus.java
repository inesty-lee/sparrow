package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

@Getter
@AllArgsConstructor
public enum AssigneeStatus implements BaseEnum {

    PENDING(0, "待处理"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝"),
    TRANSFERRED(3, "已转交"),
    ROLLBACK(4, "已回退");

    @EnumValue
    private final Integer code;
    private final String desc;
}
