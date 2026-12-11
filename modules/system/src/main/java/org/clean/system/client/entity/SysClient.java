package org.clean.system.client.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 多端客户端注册：每个前端对应一个 clientId，并归属一个认证域。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_client")
public class SysClient extends BaseEntityWithoutTenant<SysClient> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Schema(description = "客户端唯一标识，如 cms-h5")
    private String clientId;

    @Schema(description = "客户端名称")
    private String name;

    @Schema(description = "平台: PC/H5/MP/APP")
    private String platform;

    @Schema(description = "权限域: admin/b/c/open")
    private String realm;

    @Schema(description = "租户范围: PLATFORM/TENANT")
    private String tenantScope;

    @Schema(description = "绑定的租户编码，租户级客户端使用")
    private String tenantCode;

    @Schema(description = "Token 有效期（秒），空则使用全局配置")
    private Long tokenTtl;

    @Schema(description = "1启用 0禁用")
    private Integer status;
}
