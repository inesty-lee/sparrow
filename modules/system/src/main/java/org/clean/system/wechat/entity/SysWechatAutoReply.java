package org.clean.system.wechat.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_wechat_auto_reply")
public class SysWechatAutoReply extends BaseEntityWithoutTenant<SysWechatAutoReply> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private String keyword;
    /** exact/contains */
    private String matchType;
    /** text/image/news */
    private String replyType;
    private String content;
    private String mediaId;
    private Integer status;
}
