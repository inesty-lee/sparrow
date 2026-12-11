package org.clean.system.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批任务VO
 */
@Data
public class TaskVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "节点ID")
    private String nodeId;

    @Schema(description = "节点名称")
    private String nodeName;

    @Schema(description = "节点类型：1-审批，2-抄送")
    private Integer nodeType;

    @Schema(description = "审批人类型")
    private Integer setType;

    @Schema(description = "审批人类型描述")
    private String setTypeDesc;

    @Schema(description = "多人审批方式：1-依次，2-会签，3-或签")
    private Integer examineMode;

    @Schema(description = "多人审批方式描述")
    private String examineModeDesc;

    @Schema(description = "状态：0-待处理，1-已完成，2-已拒绝")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "审批人列表")
    private List<TaskAssigneeVO> assignees;
}
