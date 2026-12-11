package org.clean.cms.tag.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "标签分页查询参数")
public class TagPageQuery {

    @Schema(description = "标签名称")
    private String name;

    @Schema(description = "标签编码")
    private String code;

    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;
}