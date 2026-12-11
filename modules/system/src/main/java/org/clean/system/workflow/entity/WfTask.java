package org.clean.system.workflow.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.workflow.enums.ExamineMode;
import org.clean.system.workflow.enums.SetType;
import org.clean.system.workflow.enums.TaskStatus;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批任务（每个被激活的审批/抄送节点 = 一个 task）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("wf_task")
public class WfTask extends BaseEntity<WfTask> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "实例ID")
    private Long instanceId;

    @Schema(description = "节点唯一标识（JSON中的nodeId）")
    private String nodeId;

    @Schema(description = "节点名称")
    private String nodeName;

    @Schema(description = "节点类型：1-审批，2-抄送")
    private Integer nodeType;

    @Schema(description = "审批人类型")
    private SetType setType;

    @Schema(description = "多人审批方式")
    private ExamineMode examineMode;

    @Schema(description = "任务状态")
    private TaskStatus status;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
