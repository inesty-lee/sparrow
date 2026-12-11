package org.clean.system.task.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务类型枚举
 */
@Getter
@AllArgsConstructor
public enum TaskTypeEnum {
    
    EXPORT("export", "导出"),
    IMPORT("import", "导入"),
    REPORT("report", "报表"),
    SYNC("sync", "同步"),
    APPROVAL("approval", "审批");

    @EnumValue
    private final String code;
    private final String desc;
}
