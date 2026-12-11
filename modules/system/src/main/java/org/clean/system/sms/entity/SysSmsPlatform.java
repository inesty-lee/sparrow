package org.clean.system.sms.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

/**
 * 短信平台配置
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_sms_platform")
public class SysSmsPlatform extends BaseEntity<SysSmsPlatform> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    @Schema(description = "配置名称")
    private String name;

    @Schema(description = "短信平台：aliyun/tencent")
    private String provider;

    @Schema(description = "AccessKeyId/SecretId")
    private String accessKeyId;

    @Schema(description = "AccessKeySecret/SecretKey（加密存储）")
    private String accessKeySecret;

    @Schema(description = "默认短信签名")
    private String signName;

    @Schema(description = "腾讯云 SmsSdkAppId")
    private String appId;

    @Schema(description = "地域")
    private String region;

    @Schema(description = "是否默认：0-否，1-是")
    private Integer isDefault;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer state;
}
