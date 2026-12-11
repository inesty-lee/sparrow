package org.clean.system.feedback.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_feedback")
public class SysFeedback extends BaseEntity<SysFeedback> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long userId;

    private String type;

    private String content;

    private String images;

    private String contact;

    private Integer status;

    private String reply;

    private Long replyUserId;

    private LocalDateTime replyTime;
}
