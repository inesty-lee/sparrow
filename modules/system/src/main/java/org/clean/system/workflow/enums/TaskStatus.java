package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

/**
 * 审批任务状态
 */
@Getter
@AllArgsConstructor
public enum TaskStatus implements BaseEnum {

    PENDING(0, "待处理"),
    COMPLETED(1, "已完成"),
    REJECTED(2, "已拒绝");

    @EnumValue
    private final Integer code;
    private final String desc;
}
