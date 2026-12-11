package org.clean.system.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "图形验证码")
public class CaptchaVO {

    @Schema(description = "验证码ID，登录时回传")
    private String captchaId;

    @Schema(description = "验证码图片（base64 data URI）")
    private String imageBase64;
}
