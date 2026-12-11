package org.clean.system.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.message.enums.MessageTypeEnum;

import java.util.List;

@Data
public class MessageSendDTO {

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型")
    private MessageTypeEnum type;

    @Schema(description = "跳转链接")
    private String link;

    @Schema(description = "关联业务ID")
    private Long bizId;

    @Schema(description = "关联业务类型")
    private String bizType;

    @Schema(description = "接收用户ID列表，为空表示发送给所有用户")
    private List<Long> receiverIds;
}
