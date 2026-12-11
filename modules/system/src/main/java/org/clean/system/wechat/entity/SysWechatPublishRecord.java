package org.clean.system.wechat.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 公众号发布记录，保存 msg_data_id 用于留言管理。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_wechat_publish_record")
public class SysWechatPublishRecord extends BaseEntityWithoutTenant<SysWechatPublishRecord> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private String publishId;
    private String msgDataId;
    private String articleId;
    private String title;
    private Integer publishStatus;
}
