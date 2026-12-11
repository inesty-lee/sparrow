package org.clean.system.job.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 定时任务执行日志
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_job_log")
public class SysJobLog extends BaseEntityWithoutTenant<SysJobLog> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long jobId;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "处理器名称")
    private String handlerName;

    @Schema(description = "任务参数")
    private String param;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "耗时（毫秒）")
    private Long duration;

    @Schema(description = "执行结果：1-成功，2-失败")
    private Integer status;

    @Schema(description = "执行结果描述")
    private String result;

    @Schema(description = "异常信息")
    private String error;
}
