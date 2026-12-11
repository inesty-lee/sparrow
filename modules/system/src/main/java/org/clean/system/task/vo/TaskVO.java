package org.clean.system.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务类型：export-导出, import-导入, report-报表, sync-同步")
    private String type;

    @Schema(description = "任务类型描述")
    private String typeDesc;

    @Schema(description = "任务状态：0-执行中，1-完成，2-失败")
    private Integer state;

    @Schema(description = "任务状态描述")
    private String stateDesc;

    @Schema(description = "执行进度(0-100)")
    private Integer progress;

    @Schema(description = "结果文件路径/下载链接")
    private String result;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "创建时间")
    private LocalDateTime createDate;

    @Schema(description = "完成时间")
    private LocalDateTime endTime;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "操作链接（点击跳转）")
    private String actionUrl;
}
