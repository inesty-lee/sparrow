package org.clean.system.workflow.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.workflow.enums.AssigneeStatus;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务审批人（多人审批时每人一条，同时作为审批记录）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("wf_task_assignee")
public class WfTaskAssignee extends BaseEntity<WfTaskAssignee> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "实例ID")
    private Long instanceId;

    @Schema(description = "审批人ID")
    private Long userId;

    @Schema(description = "审批人姓名")
    private String userName;

    @Schema(description = "审批顺序（依次审批时有效）")
    private Integer seq;

    @Schema(description = "状态")
    private AssigneeStatus status;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "转交目标用户ID")
    private Long transferToId;

    @Schema(description = "转交目标用户姓名")
    private String transferToName;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
