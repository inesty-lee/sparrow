package org.clean.cms.tag.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "标签修改DTO")
public class TagModifyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "标签ID不能为空")
    @Schema(description = "标签ID")
    private Long id;

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50, message = "标签名称长度不能超过50个字符")
    @Schema(description = "标签名称")
    private String name;

    @NotBlank(message = "标签编码不能为空")
    @Size(max = 50, message = "标签编码长度不能超过50个字符")
    @Schema(description = "标签编码")
    private String code;

    @Schema(description = "标签颜色")
    @Size(max = 100, message = "标签颜色长度不能超过20个字符")
    private String color;

    @Schema(description = "描述")
    @Size(max = 255, message = "描述长度不能超过255个字符")
    private String description;

    @Schema(description = "排序值")
    private Integer sortOrder;

    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;
}