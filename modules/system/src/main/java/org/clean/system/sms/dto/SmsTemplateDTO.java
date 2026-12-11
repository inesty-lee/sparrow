package org.clean.system.sms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "短信场景模板")
public class SmsTemplateDTO {

    private Long id;

    @NotBlank(message = "请输入业务场景")
    @Size(max = 50, message = "业务场景不能超过50个字符")
    private String scene;

    @NotNull(message = "请选择短信平台")
    private Long platformId;

    @NotBlank(message = "请输入平台模板ID")
    @Size(max = 100, message = "平台模板ID不能超过100个字符")
    private String templateCode;

    @Schema(description = "签名，为空时使用平台默认签名")
    private String signName;

    @Schema(description = "本地模板内容，用于预览，如：您的验证码是{code}")
    @Size(max = 1000, message = "模板内容不能超过1000个字符")
    private String content;

    @Schema(description = "参数名，逗号分隔，腾讯云按此顺序组装参数")
    @Size(max = 500, message = "参数名不能超过500个字符")
    private String paramNames;

    private Integer state;

    private String remark;
}
