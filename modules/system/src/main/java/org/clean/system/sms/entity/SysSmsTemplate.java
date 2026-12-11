package org.clean.system.sms.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

/**
 * 短信场景模板
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_sms_template")
public class SysSmsTemplate extends BaseEntity<SysSmsTemplate> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    @Schema(description = "业务场景，如 LOGIN_CODE")
    private String scene;

    @Schema(description = "短信平台配置ID")
    private Long platformId;

    @Schema(description = "平台模板ID/Code")
    private String templateCode;

    @Schema(description = "签名，为空时使用平台默认签名")
    private String signName;

    @Schema(description = "本地模板内容，用于预览，如：您的验证码是{code}")
    private String content;

    @Schema(description = "参数名，逗号分隔，腾讯云按此顺序组装参数")
    private String paramNames;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer state;
}
