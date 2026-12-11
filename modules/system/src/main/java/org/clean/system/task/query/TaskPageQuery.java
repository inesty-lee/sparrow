package org.clean.system.task.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.task.enums.TaskStateEnum;
import org.clean.system.task.enums.TaskTypeEnum;

@Data
public class TaskPageQuery {

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务类型")
    private TaskTypeEnum taskType;

    @Schema(description = "任务状态")
    private TaskStateEnum state;
}
