package org.clean.system.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResubmitDTO {

    @NotNull(message = "原实例ID不能为空")
    @Schema(description = "原实例ID")
    private Long instanceId;

    @Schema(description = "流程标题（不填则使用原标题）")
    private String title;

    @Schema(description = "业务表单数据（用于条件分支判断）")
    private Map<String, Object> formData;

    @Schema(description = "自选审批人（key=nodeId, value=审批人ID列表）")
    private Map<String, List<Long>> selectedApprovers;
}
