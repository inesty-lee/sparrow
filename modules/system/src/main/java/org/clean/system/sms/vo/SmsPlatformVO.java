package org.clean.system.sms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "短信平台配置")
public class SmsPlatformVO {

    private Long id;
    private String name;
    private String provider;
    private String providerName;
    private String accessKeyId;
    private String signName;
    private String appId;
    private String region;
    private Integer isDefault;
    private Integer state;
    private String remark;
    private boolean secretConfigured;
    private LocalDateTime createTime;
}
