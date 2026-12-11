package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号图文草稿保存DTO")
public class WeChatArticleSaveDTO {

    private Long accountId;
    /** 草稿 media_id，新建时为空 */
    private String mediaId;
    private String title;
    private String author;
    private String digest;
    private String content;
    private String contentSourceUrl;
    /** 封面图片永久素材 media_id */
    private String thumbMediaId;
    private Integer showCoverPic;
    private Integer needOpenComment;
    private Integer onlyFansCanComment;
}
