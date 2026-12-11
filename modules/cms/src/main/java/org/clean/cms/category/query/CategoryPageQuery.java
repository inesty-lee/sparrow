package org.clean.cms.category.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "分类分页查询参数")
public class CategoryPageQuery {

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "分类编码")
    private String code;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;
}