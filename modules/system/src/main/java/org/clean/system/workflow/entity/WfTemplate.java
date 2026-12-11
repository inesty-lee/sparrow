package org.clean.system.workflow.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.io.Serial;
import java.io.Serializable;

/**
 * 流程模板
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("wf_template")
public class WfTemplate extends BaseEntity<WfTemplate> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "模板ID")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "模板类型：1-动态表单，2-模块发起")
    private Integer templateType;

    @Schema(description = "业务模块标识（模块发起模板绑定，如 contract；动态表单模板为空，可多模板共用同一模块）")
    private String bizType;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "表单设计JSON（动态表单字段定义，菜单发起审批时使用）")
    private String formSchema;

    @Schema(description = "业务展示字段配置JSON（业务发起审批时展示的字段，格式：{fields:[{field,label}]}）")
    private String bizDisplaySchema;

    @Schema(description = "流程定义JSON（scWorkflow设计器输出的完整JSON树）")
    private String processDefinition;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer state;

    @Schema(description = "排序号")
    private Integer sort;
}
