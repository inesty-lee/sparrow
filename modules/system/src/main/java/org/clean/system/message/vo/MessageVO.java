package org.clean.system.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.message.enums.MessageTypeEnum;

import java.time.LocalDateTime;

@Data
public class MessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型")
    private MessageTypeEnum type;

    @Schema(description = "消息类型描述")
    private String typeDesc;

    @Schema(description = "读取状态：0-未读，1-已读")
    private Integer readStatus;

    @Schema(description = "读取状态描述")
    private String readStatusDesc;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "跳转链接")
    private String link;

    @Schema(description = "发送者名称")
    private String senderName;

    @Schema(description = "创建时间")
    private LocalDateTime ctime;

    @Schema(description = "备注/摘要")
    private String remark;

    @Schema(description = "接收记录ID")
    private Long receiverRecordId;
}
