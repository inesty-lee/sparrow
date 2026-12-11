package org.clean.cms.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentSaveDTO {
    @NotNull
    private Long articleId;

    private Long parentId;

    @NotBlank
    private String content;
}
