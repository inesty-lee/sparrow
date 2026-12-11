package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "公众号图文发布结果")
public class WeChatPublishResultVO {

    private String publishId;
    private String msgDataId;
    private String articleId;
    private Integer publishStatus;
    private List<String> articleUrls = new ArrayList<>();
}
