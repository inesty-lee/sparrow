package org.clean.system.export.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExportTemplateVO {

    @Schema(description = "模板ID")
    private Long id;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "模块类型")
    private String moduleType;

    @Schema(description = "创建者ID")
    private Long userId;

    @Schema(description = "是否默认模板")
    private Integer isDefault;

    @Schema(description = "字段配置")
    private List<ExportColumnConfig> columnConfig;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
