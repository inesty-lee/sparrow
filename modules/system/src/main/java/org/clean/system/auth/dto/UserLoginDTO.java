package org.clean.system.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.ClientType;
import org.clean.common.secure.LoginType;

@Data
@Schema(description = "用户登录基础DTO")
public abstract class UserLoginDTO {

    @Schema(description = "登录类型")
    private LoginType loginType;
    
    @Schema(description = "租户编码")
    private String tenantCode;

    @Schema(description = "客户端类型: admin/mobile/portal/mini-app")
    private ClientType clientType = ClientType.ADMIN;

    @Schema(description = "客户端标识，对应 sys_client.client_id")
    private String clientId;

    @Schema(description = "认证域，由客户端配置解析")
    private AuthRealm realm;
}