package org.clean.system.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 发起审批DTO
 */
@Data
public class StartApprovalDTO {

    @Schema(description = "流程模板ID")
    private Long templateId;

    @Schema(description = "业务类型（可选兜底：正常由模板绑定的 bizType 解析，个别旧模板未绑定模块时才需要调用方显式传入，如 contract、article_publish）")
    private String bizType;

    @Schema(description = "业务ID（可选，用于关联业务数据）")
    private Long bizId;

    @NotNull(message = "流程标题不能为空")
    @Schema(description = "流程标题")
    private String title;

    @Schema(description = "表单数据（格式：{field: value}）")
    private Object formData;

    @Schema(description = "自选审批人（key=nodeId, value=审批人ID列表）")
    private Map<String, List<Long>> selectedApprovers;
}
