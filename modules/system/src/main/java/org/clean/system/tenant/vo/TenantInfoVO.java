package org.clean.system.tenant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户信息VO（公开展示）
 * 只包含可公开的基本信息
 */
@Data
@Schema(description = "租户信息视图对象")
public class TenantInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "租户名称")
    private String tenantName;

    @Schema(description = "租户编码")
    private String tenantCode;

    @Schema(description = "租户Logo")
    private String logo;
}
