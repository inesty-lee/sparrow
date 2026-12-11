package org.clean.system.auth.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SmsCodeReq {

    @Schema(title = "手机号")
    private String phone;

    @Schema(title = "图形验证码ID")
    private String captchaId;

    @Schema(title = "图形验证码")
    private String captchaCode;
}
