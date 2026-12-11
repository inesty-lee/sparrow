package org.clean.system.sms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Schema(description = "短信测试发送")
public class SmsTestDTO {

    @NotNull(message = "请选择短信平台")
    private Long platformId;

    @NotNull(message = "请选择短信模板")
    private Long templateId;

    @NotBlank(message = "请输入手机号")
    private String phone;

    @Schema(description = "模板参数，如 {\"code\":\"123456\"}")
    private Map<String, String> params = new LinkedHashMap<>();
}
