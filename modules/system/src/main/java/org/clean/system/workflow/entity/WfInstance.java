package org.clean.system.workflow.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.workflow.enums.InstanceStatus;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 流程实例
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("wf_instance")
public class WfInstance extends BaseEntity<WfInstance> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "实例ID")
    private Long id;

    @Schema(description = "模板ID")
    private Long templateId;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "流程标题")
    private String title;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "申请人ID")
    private Long applicantId;

    @Schema(description = "申请人姓名")
    private String applicantName;

    @Schema(description = "流程定义JSON快照（发起时冻结）")
    private String processDefinition;

    @Schema(description = "表单数据JSON（格式：{field: value}）")
    private String formData;

    @Schema(description = "自选审批人JSON（发起人自选节点的审批人信息）")
    private String selectedApprovers;

    @Schema(description = "流程状态")
    private InstanceStatus status;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "父实例ID（重新发起时关联原实例）")
    private Long parentInstanceId;
}
