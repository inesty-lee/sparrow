package org.clean.cms.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "分类保存DTO")
public class CategorySaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    @Schema(description = "分类名称")
    private String name;

    @NotBlank(message = "分类编码不能为空")
    @Size(max = 50, message = "分类编码长度不能超过50个字符")
    @Schema(description = "分类编码")
    private String code;

    @NotNull(message = "父级ID不能为空")
    @Schema(description = "父级ID，0表示顶级分类")
    private Long parentId = 0L;

    @Schema(description = "层级")
    private Integer level = 1;

    @Schema(description = "排序值")
    private Integer sortOrder = 0;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "描述")
    @Size(max = 255, message = "描述长度不能超过255个字符")
    private String description;

    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status = 1;
}