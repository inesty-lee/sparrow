package org.clean.system.sms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "短信发送日志")
public class SmsLogVO {

    private Long id;
    private String scene;
    private String phone;
    private Long platformId;
    private String platformName;
    private String provider;
    private Long templateId;
    private String templateCode;
    private String requestId;
    private Integer status;
    private String statusName;
    private String errorCode;
    private String errorMessage;
    private Long costTime;
    private Long operatorId;
    private LocalDateTime createTime;
}
