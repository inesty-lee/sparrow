package org.clean.system.message.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.message.enums.MessageTypeEnum;

@Data
public class MessagePageQuery {

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息类型")
    private MessageTypeEnum type;

    @Schema(description = "读取状态：0-未读，1-已读")
    private Integer readStatus;
}
