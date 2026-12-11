package org.clean.system.sms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "短信场景模板")
public class SmsTemplateVO {

    private Long id;
    private String scene;
    private Long platformId;
    private String platformName;
    private String provider;
    private String templateCode;
    private String signName;
    private String content;
    private String paramNames;
    private Integer state;
    private String remark;
    private LocalDateTime createTime;
}
