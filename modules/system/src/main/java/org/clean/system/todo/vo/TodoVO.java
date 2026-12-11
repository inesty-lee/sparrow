package org.clean.system.todo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TodoVO {

    @Schema(description = "待办ID")
    private String id;

    @Schema(description = "待办类型：approval-审批, task-异步任务, cc-抄送")
    private String todoType;

    @Schema(description = "待办类型描述")
    private String todoTypeDesc;

    @Schema(description = "待办标题")
    private String title;

    @Schema(description = "待办摘要")
    private String summary;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "优先级：1-普通，2-重要，3-紧急")
    private Integer priority;

    @Schema(description = "发起人")
    private String initiatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "跳转链接")
    private String actionUrl;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "进度（异步任务用）")
    private Integer progress;

    @Schema(description = "结果链接（异步任务用）")
    private String resultUrl;
}
