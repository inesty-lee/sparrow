package org.clean.system.message.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Table("sys_message_receiver")
public class SysMessageReceiver implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "租户ID")
    @Column(tenantId = true)
    private Long tenantId;

    @Schema(description = "消息ID")
    private Long messageId;

    @Schema(description = "接收用户ID")
    private Long receiverId;

    @Schema(description = "读取状态：0-未读，1-已读")
    private Integer readStatus;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "逻辑删除：0-未删除，1-已删除")
    @Column(isLogicDelete = true)
    private Integer deleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
