package org.clean.system.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 流程模板DTO
 */
@Data
public class TemplateDTO {

    @Schema(description = "模板ID（更新时必填）")
    private Long id;

    @NotBlank(message = "模板名称不能为空")
    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "模板类型：1-动态表单，2-模块发起")
    private Integer templateType;

    @Schema(description = "业务模块标识（模块发起模板配置字段时选择绑定，如 contract；可多模板共用同一模块）")
    private String bizType;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "表单设计JSON（动态表单字段定义，菜单发起审批时使用）")
    private String formSchema;

    @Schema(description = "业务展示字段配置JSON（业务发起审批时展示的字段）")
    private String bizDisplaySchema;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "流程定义JSON（scWorkflow设计器输出的完整JSON树）")
    private String processDefinition;
}
