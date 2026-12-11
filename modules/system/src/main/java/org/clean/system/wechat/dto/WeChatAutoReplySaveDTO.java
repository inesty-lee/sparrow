package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "自动回复保存DTO")
public class WeChatAutoReplySaveDTO {

    private Long id;
    private Long accountId;
    private String keyword;
    private String matchType;
    private String replyType;
    private String content;
    private String mediaId;
    private Integer status;
}
