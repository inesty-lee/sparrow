package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "公众号已发布图文分页")
public class WeChatPublishedPageVO {

    private long total;
    private List<WeChatPublishedVO> items = new ArrayList<>();
}
