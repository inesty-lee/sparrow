package org.clean.system.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务审批人VO
 */
@Data
public class TaskAssigneeVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "审批人ID")
    private Long userId;

    @Schema(description = "审批人姓名")
    private String userName;

    @Schema(description = "审批顺序")
    private Integer seq;

    @Schema(description = "状态：0-待处理，1-已通过，2-已拒绝，3-已转交")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "转交目标用户姓名")
    private String transferToName;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
