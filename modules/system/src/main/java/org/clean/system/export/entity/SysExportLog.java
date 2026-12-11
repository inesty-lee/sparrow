package org.clean.system.export.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Table("sys_export_log")
public class SysExportLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "租户ID")
    @Column(tenantId = true)
    private Long tenantId;

    @Schema(description = "导出类型")
    private String exportType;

    @Schema(description = "导出名称")
    private String exportName;

    @Schema(description = "查询参数JSON")
    private String queryParams;

    @Schema(description = "附件ID")
    private Long attachmentId;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "导出行数")
    private Integer rowCount;

    @Schema(description = "状态：0-进行中，1-成功，2-失败")
    private Integer status;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "耗时（毫秒）")
    private Integer costTime;

    @Schema(description = "导出人ID")
    private Long exporterId;

    @Schema(description = "导出人名称")
    private String exporterName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
