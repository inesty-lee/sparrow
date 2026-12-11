package org.clean.system.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程实例VO
 */
@Data
public class InstanceVO {

    @Schema(description = "实例ID")
    private Long id;

    @Schema(description = "流程标题")
    private String title;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "申请人ID")
    private Long applicantId;

    @Schema(description = "申请人姓名")
    private String applicantName;

    @Schema(description = "流程定义JSON")
    private String processDefinition;

    @Schema(description = "表单设计JSON")
    private String formSchema;

    @Schema(description = "表单数据JSON（格式：{field: value}）")
    private String formData;

    @Schema(description = "业务展示字段配置JSON（从模板获取，用于展示业务数据时获取label）")
    private String bizDisplaySchema;

    @Schema(description = "选定的审批人JSON")
    private String selectedApprovers;

    @Schema(description = "状态：0-审批中，1-已通过，2-已拒绝，3-已撤回")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "父实例ID（重新发起时关联原实例）")
    private Long parentInstanceId;

    @Schema(description = "审批任务列表")
    private List<TaskVO> tasks;

    @Schema(description = "审批历史记录")
    private List<RecordVO> records;
}
