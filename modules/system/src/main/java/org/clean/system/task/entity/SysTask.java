package org.clean.system.task.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.task.enums.TaskStateEnum;
import org.clean.system.task.enums.TaskTypeEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异步任务实体
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_task")
public class SysTask extends BaseEntity<SysTask> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务类型")
    private TaskTypeEnum taskType;

    @Schema(description = "任务状态：0-执行中，1-完成，2-失败")
    private TaskStateEnum state;

    @Schema(description = "执行进度(0-100)")
    private Integer progress;

    @Schema(description = "结果文件路径")
    private String result;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务参数JSON")
    private String bizParams;

    @Schema(description = "创建用户ID")
    private Long userId;

    @Schema(description = "指派给用户ID（审批任务使用）")
    private Long assigneeId;

    @Schema(description = "关联业务ID")
    private Long bizId;

    @Schema(description = "操作链接（点击跳转）")
    private String actionUrl;

    @Schema(description = "开始执行时间")
    private LocalDateTime startTime;

    @Schema(description = "完成时间")
    private LocalDateTime endTime;
}
