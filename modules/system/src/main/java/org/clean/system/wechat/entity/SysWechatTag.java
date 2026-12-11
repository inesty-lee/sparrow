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
@Table("sys_wechat_tag")
public class SysWechatTag extends BaseEntityWithoutTenant<SysWechatTag> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private Long tagId;
    private String name;
    private Integer fanCount;
}
