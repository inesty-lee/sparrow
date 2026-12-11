package org.clean.system.job.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 定时任务（系统级，无租户隔离）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_job")
public class SysJob extends BaseEntityWithoutTenant<SysJob> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "任务处理器Bean名称")
    private String handlerName;

    @Schema(description = "任务参数")
    private String param;

    @Schema(description = "cron表达式（6位）")
    private String cron;

    @Schema(description = "状态：0-停止，1-运行中")
    private Integer status;

    @Schema(description = "下次执行时间")
    @Column(ignore = true)
    private String nextFireTime;
}
