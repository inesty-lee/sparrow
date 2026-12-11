package org.clean.system.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审批操作DTO
 */
@Data
public class ApprovalDTO {

    @NotNull(message = "实例ID不能为空")
    @Schema(description = "流程实例ID")
    private Long instanceId;

    @NotNull(message = "审批动作不能为空")
    @Schema(description = "审批动作：1-通过，2-拒绝，3-回退，4-转交")
    private Integer action;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "转交目标用户ID（转交时必填）")
    private Long transferToId;
}
