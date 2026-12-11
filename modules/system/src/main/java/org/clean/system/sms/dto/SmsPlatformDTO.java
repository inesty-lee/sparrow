package org.clean.system.sms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "短信平台配置")
public class SmsPlatformDTO {

    private Long id;

    @NotBlank(message = "请输入配置名称")
    @Size(max = 100, message = "配置名称不能超过100个字符")
    private String name;

    @NotBlank(message = "请选择短信平台")
    private String provider;

    @NotBlank(message = "请输入 AccessKeyId/SecretId")
    private String accessKeyId;

    @Schema(description = "AccessKeySecret/SecretKey，编辑时留空表示不修改")
    private String accessKeySecret;

    @NotBlank(message = "请输入短信签名")
    private String signName;

    @Schema(description = "腾讯云 SmsSdkAppId")
    private String appId;

    private String region;

    private Integer state;

    private String remark;
}
