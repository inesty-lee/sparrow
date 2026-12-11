package org.clean.system.task.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum TaskStateEnum {
    
    RUNNING(0, "执行中"),
    COMPLETED(1, "完成"),
    FAILED(2, "失败");

    @EnumValue
    private final int code;
    private final String desc;
}
