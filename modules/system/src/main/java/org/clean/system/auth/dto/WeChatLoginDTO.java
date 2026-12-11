package org.clean.system.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "微信登录DTO")
public class WeChatLoginDTO extends UserLoginDTO {

    @Schema(description = "应用类型: MINI_PROGRAM/MP/APP")
    private String appType;

    @Schema(description = "公众号/小程序AppId，多应用时用于精确匹配")
    private String appId;

    @Schema(description = "微信登录code（服务端换取openId/unionId）")
    private String code;

    @Schema(description = "微信昵称（仅用于首次建号展示）")
    private String nickname;

    @Schema(description = "微信头像（仅用于首次建号展示）")
    private String avatar;

    public WeChatLoginDTO() {
    }

    public WeChatLoginDTO(String appType, String code) {
        this.appType = appType;
        this.code = code;
    }
}
