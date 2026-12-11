package org.clean.system.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.secure.LoginType;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "账号密码登录DTO")
public class UsernamePasswordLoginDTO extends UserLoginDTO {
    
    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "验证码ID")
    private String captchaId;

    @Schema(description = "验证码")
    private String captchaCode;

    public UsernamePasswordLoginDTO() {
        this.setLoginType(LoginType.USERNAME_PASSWORD);
    }
    
    public UsernamePasswordLoginDTO(String username, String password) {
        this.username = username;
        this.password = password;
        this.setLoginType(LoginType.USERNAME_PASSWORD);
    }
    
}
