package org.clean.system.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功返回的 Token 信息
 */
@Data
@NoArgsConstructor
@Schema(description = "Token信息")
public class TokenVO {

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "token类型", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "前端需要携带的请求头名称", example = "Authorization")
    private String tokenName;

    @Schema(description = "认证域: admin/b/c")
    private String realm;

    @Schema(description = "客户端标识")
    private String clientId;

    public TokenVO(String token) {
        this.token = token;
        this.tokenType = "Bearer";
    }

    public TokenVO(String token, String tokenName, String realm, String clientId) {
        this.token = token;
        this.tokenType = "Bearer";
        this.tokenName = tokenName;
        this.realm = realm;
        this.clientId = clientId;
    }
}
