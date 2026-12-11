package org.clean.system.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "意见反馈提交DTO")
public class SysFeedbackSaveDTO implements Serializable {

    @Schema(description = "反馈类型: bug-功能异常, suggestion-产品建议, complaint-投诉举报, other-其他")
    private String type;

    @NotBlank(message = "问题描述不能为空")
    @Size(min = 10, max = 500, message = "问题描述长度需在10-500字之间")
    @Schema(description = "问题描述")
    private String content;

    @Schema(description = "图片URL，多个用逗号分隔")
    private String images;

    @Schema(description = "联系方式")
    private String contact;
}
