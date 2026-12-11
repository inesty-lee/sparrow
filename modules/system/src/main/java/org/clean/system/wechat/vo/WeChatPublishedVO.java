package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号已发布图文")
public class WeChatPublishedVO {

    private String articleId;
    private String title;
    private String digest;
    private String url;
    private String thumbUrl;
    private String updateTime;
}
