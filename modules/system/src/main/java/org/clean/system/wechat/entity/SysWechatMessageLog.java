package org.clean.system.wechat.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_wechat_message_log")
public class SysWechatMessageLog extends BaseEntityWithoutTenant<SysWechatMessageLog> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private String openId;
    /** template/customer/callback */
    private String msgType;
    private String templateId;
    private String content;
    private Integer status;
    private String errorMsg;
    private String response;
    private LocalDateTime sendTime;
}
