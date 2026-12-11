package org.clean.cms.article.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发起文章审批DTO
 */
@Data
public class ArticleApprovalDTO {

    @NotNull(message = "文章ID不能为空")
    @Schema(description = "文章ID")
    private Long articleId;

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "流程模板ID")
    private Long templateId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "流程标题")
    private String title;
}
