package org.clean.system.feedback.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "意见反馈VO")
public class SysFeedbackVO implements Serializable {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "反馈类型")
    private String type;

    @Schema(description = "反馈类型文本")
    private String typeText;

    @Schema(description = "问题描述")
    private String content;

    @Schema(description = "图片URL列表")
    private String[] images;

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "状态: 0-待处理, 1-已处理")
    private Integer status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "回复内容")
    private String reply;

    @Schema(description = "回复时间")
    private LocalDateTime replyTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
