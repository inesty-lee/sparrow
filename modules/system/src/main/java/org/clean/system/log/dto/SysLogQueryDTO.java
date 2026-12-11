package org.clean.system.log.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 日志查询DTO
 */
@Data
@Schema(description = "日志查询条件")
public class SysLogQueryDTO {

    @Schema(description = "操作用户ID")
    private Long operatorId;

    @Schema(description = "操作用户名称")
    private String operator;

    @Schema(description = "日志类型：0-操作日志，1-登录日志")
    private String logType;

    @Schema(description = "操作类型")
    private Integer operateType;

    @Schema(description = "日志标题（模糊查询）")
    private String title;

    @Schema(description = "请求URI（模糊查询）")
    private String requestUri;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "请求状态：0-错误，1-正常")
    private Integer requestState;

    @Schema(description = "操作目标ID")
    private String targetId;

    @Schema(description = "模块名称（如 system-user，兼容历史日志的 targetType 匹配）")
    private String moduleName;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "客户端IP")
    private String remoteAddr;

    @Schema(description = "当前页码", example = "1")
    private Integer pageNumber = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;
}
