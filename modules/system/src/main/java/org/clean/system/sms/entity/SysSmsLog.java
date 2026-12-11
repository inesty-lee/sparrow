package org.clean.system.sms.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

/**
 * 短信发送日志
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_sms_log")
public class SysSmsLog extends BaseEntity<SysSmsLog> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    @Schema(description = "业务场景")
    private String scene;

    @Schema(description = "手机号（脱敏）")
    private String phone;

    @Schema(description = "短信平台配置ID")
    private Long platformId;

    @Schema(description = "短信平台名称")
    private String platformName;

    @Schema(description = "短信平台类型")
    private String provider;

    @Schema(description = "模板配置ID")
    private Long templateId;

    @Schema(description = "平台模板ID/Code")
    private String templateCode;

    @Schema(description = "平台请求ID")
    private String requestId;

    @Schema(description = "发送状态：0-失败，1-成功")
    private Integer status;

    @Schema(description = "错误码")
    private String errorCode;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "耗时（毫秒）")
    private Long costTime;

    @Schema(description = "操作人ID")
    private Long operatorId;
}
