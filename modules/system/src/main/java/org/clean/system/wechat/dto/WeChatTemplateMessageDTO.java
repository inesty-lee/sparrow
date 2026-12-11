package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(description = "模板消息发送DTO")
public class WeChatTemplateMessageDTO {

    private Long accountId;
    /** 单个接收人，兼容旧调用 */
    private String openId;
    /** 多个接收人，优先使用 */
    private List<String> openIds;
    private String templateId;
    private String url;
    private String clientMsgId;
    /** 模板数据，如 {"first":{"value":"..."},"keyword1":{"value":"..."}} */
    private Map<String, Object> data;
}
