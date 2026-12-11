package org.clean.system.message.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.message.enums.MessageTypeEnum;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("sys_message")
public class SysMessage extends BaseEntity<SysMessage> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "发送用户ID，0表示系统")
    private Long senderId;

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型：1-系统通知，2-业务消息，3-待办事项")
    private MessageTypeEnum type;

    @Schema(description = "关联业务ID")
    private Long bizId;

    @Schema(description = "关联业务类型")
    private String bizType;

    @Schema(description = "跳转链接")
    private String link;
}