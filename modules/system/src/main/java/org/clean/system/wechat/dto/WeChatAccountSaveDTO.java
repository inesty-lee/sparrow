package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号账号保存DTO")
public class WeChatAccountSaveDTO {

    private Long id;
    private String accountName;
    private String appId;
    private String appSecret;
    private String token;
    private String encodingAesKey;
    private String accountType;
    private String appType;
    private Integer verified;
    private Integer status;
    private String remark;
}
