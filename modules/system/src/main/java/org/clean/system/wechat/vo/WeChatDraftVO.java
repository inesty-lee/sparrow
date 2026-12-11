package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号图文草稿")
public class WeChatDraftVO {

    private String mediaId;
    private String title;
    private String author;
    private String digest;
    private String content;
    private String contentSourceUrl;
    private String thumbMediaId;
    private String thumbUrl;
    private Integer showCoverPic;
    private Integer needOpenComment;
    private Integer onlyFansCanComment;
    private String updateTime;
}
