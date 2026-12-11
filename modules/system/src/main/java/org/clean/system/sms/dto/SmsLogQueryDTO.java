package org.clean.system.sms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "短信发送日志查询")
public class SmsLogQueryDTO {

    private String phone;

    private String scene;

    @Schema(description = "发送状态：0-失败，1-成功")
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private Integer pageNumber = 1;

    private Integer pageSize = 10;
}
