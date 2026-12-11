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
@Table("sys_wechat_material")
public class SysWechatMaterial extends BaseEntityWithoutTenant<SysWechatMaterial> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private String mediaId;
    /** image/voice/video/news */
    private String materialType;
    private String name;
    private String url;
    private String thumbMediaId;
    private Long size;
    private String localPath;
    private LocalDateTime wxUpdateTime;
}
