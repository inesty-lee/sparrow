package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "公众号草稿分页")
public class WeChatDraftPageVO {

    private long total;
    private List<WeChatDraftVO> items = new ArrayList<>();
}
