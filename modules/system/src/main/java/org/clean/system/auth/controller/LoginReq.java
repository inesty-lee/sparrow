package org.clean.system.auth.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.common.secure.ClientType;
import org.clean.common.secure.LoginType;
import org.clean.system.auth.dto.EmailCodeLoginDTO;
import org.clean.system.auth.dto.PhoneCodeLoginDTO;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.dto.UsernamePasswordLoginDTO;
import org.clean.system.auth.dto.WeChatLoginDTO;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

@Data
public class LoginReq {

    @Schema(title = "登录类型")
    private LoginType loginType;
    @Schema(title = "租户编码")
    private String tenantCode;
    @Schema(title = "客户端类型: admin/mobile/portal/mini-app")
    private String clientType;
    @Schema(title = "客户端标识，对应 sys_client.client_id")
    private String clientId;
    @Schema(title = "登录名")
    private String username;
    @Schema(title = "密码")
    private String password;
    @Schema(title = "手机号")
    private String phone;
    @Schema(title = "短信验证码")
    private String smsCode;
    @Schema(title = "邮箱")
    private String email;
    @Schema(title = "邮箱码")
    private String emailCode;
    @Schema(title = "微信应用类型: MINI_PROGRAM/MP/APP")
    private String appType;
    @Schema(title = "微信应用AppId（多公众号时精确匹配）")
    private String appId;
    @Schema(title = "微信登录code（服务端换取openId/unionId）")
    private String code;
    @Schema(title = "微信昵称（仅首次建号使用）")
    private String nickname;
    @Schema(title = "微信头像（仅首次建号使用）")
    private String avatar;
    @Schema(title = "验证码ID（账号密码登录必传）")
    private String captchaId;
    @Schema(title = "验证码（账号密码登录必传）")
    private String captchaCode;

    @Schema(hidden = true)
    public UserLoginDTO getLoginDTO() {
        Assert.notNull(loginType, "loginType must be provided");
        UserLoginDTO dto = switch (loginType) {
            case USERNAME_PASSWORD -> {
                UsernamePasswordLoginDTO passwordDto = new UsernamePasswordLoginDTO(username, password);
                passwordDto.setCaptchaId(captchaId);
                passwordDto.setCaptchaCode(captchaCode);
                yield passwordDto;
            }
            case PHONE_SMS -> new PhoneCodeLoginDTO(phone, smsCode);
            case EMAIL_CODE -> new EmailCodeLoginDTO(email, emailCode);
            case WECHAT_MINI_PROGRAM, WECHAT_MP, WECHAT_APP -> {
                WeChatLoginDTO weChat = new WeChatLoginDTO(
                        StringUtils.hasText(appType) ? appType : loginType.name(), code);
                weChat.setAppId(appId);
                weChat.setNickname(nickname);
                weChat.setAvatar(avatar);
                yield weChat;
            }
        };
        dto.setLoginType(loginType);
        dto.setTenantCode(tenantCode);
        dto.setClientType(resolveClientType());
        dto.setClientId(clientId);
        return dto;
    }

    private ClientType resolveClientType() {
        if (StringUtils.hasText(clientType)) {
            return ClientType.fromCode(clientType);
        }
        return switch (loginType) {
            case USERNAME_PASSWORD, EMAIL_CODE -> ClientType.ADMIN;
            case PHONE_SMS, WECHAT_MP, WECHAT_APP -> ClientType.MOBILE;
            case WECHAT_MINI_PROGRAM -> ClientType.MINI_APP;
        };
    }
}
