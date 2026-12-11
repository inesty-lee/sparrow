package org.clean.system.export.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExportLogVO {

    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "导出类型")
    private String exportType;

    @Schema(description = "导出名称")
    private String exportName;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "文件大小描述")
    private String fileSizeStr;

    @Schema(description = "导出行数")
    private Integer rowCount;

    @Schema(description = "状态：0-进行中，1-成功，2-失败")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "耗时（毫秒）")
    private Integer costTime;

    @Schema(description = "导出人ID")
    private Long exporterId;

    @Schema(description = "导出人名称")
    private String exporterName;

    @Schema(description = "附件ID")
    private Long attachmentId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
