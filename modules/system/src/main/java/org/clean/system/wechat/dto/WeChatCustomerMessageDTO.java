package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(description = "客服消息发送DTO")
public class WeChatCustomerMessageDTO {

    private Long accountId;
    /** 单个接收人，兼容旧调用 */
    private String openId;
    /** 多个接收人，优先使用 */
    private List<String> openIds;
    /** text/image/news/voice/video */
    private String msgType;
    private String content;
    private String mediaId;
    private Map<String, Object> extra;
}
