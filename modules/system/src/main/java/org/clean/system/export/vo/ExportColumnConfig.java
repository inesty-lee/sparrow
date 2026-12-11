package org.clean.system.export.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ExportColumnConfig {

    @Schema(description = "字段名")
    private String field;

    @Schema(description = "表头标题")
    private String title;

    @Schema(description = "列宽")
    private Integer width;

    @Schema(description = "字典编码")
    private String dict;

    @Schema(description = "子列(复杂表头)")
    private List<ExportColumnConfig> children;
}
