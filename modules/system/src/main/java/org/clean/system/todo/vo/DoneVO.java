package org.clean.system.todo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DoneVO {

    @Schema(description = "记录ID")
    private String id;

    @Schema(description = "类型：approval-审批, task-异步任务, cc-抄送")
    private String todoType;

    @Schema(description = "类型描述")
    private String todoTypeDesc;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "处理结果")
    private String result;

    @Schema(description = "处理意见")
    private String comment;

    @Schema(description = "发起人")
    private String initiatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "跳转链接")
    private String actionUrl;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;
}
