package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "JS-SDK签名配置")
public class WeChatJsSdkConfigVO {

    private String appId;
    private String timestamp;
    private String nonceStr;
    private String signature;
    private String url;
}
