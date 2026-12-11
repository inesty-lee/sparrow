package org.clean.system.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流程模板VO
 */
@Data
public class TemplateVO {

    @Schema(description = "模板ID")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "模板类型：1-业务，2-系统")
    private Integer templateType;

    @Schema(description = "模板类型描述")
    private String templateTypeDesc;

    @Schema(description = "业务模块标识（模块发起模板绑定，如 contract；可多模板共用）")
    private String bizType;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "表单设计JSON（菜单发起审批时使用）")
    private String formSchema;

    @Schema(description = "业务展示字段配置JSON（业务发起审批时展示的字段）")
    private String bizDisplaySchema;

    @Schema(description = "状态")
    private Integer state;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "流程定义JSON")
    private String processDefinition;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
