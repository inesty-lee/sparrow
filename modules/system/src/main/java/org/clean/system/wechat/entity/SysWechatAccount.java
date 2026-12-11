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
@Table("sys_wechat_account")
public class SysWechatAccount extends BaseEntityWithoutTenant<SysWechatAccount> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private String accountName;
    private String appId;
    private String appSecret;
    private String token;
    private String encodingAesKey;
    /** SERVICE / SUBSCRIPTION */
    private String accountType;
    /** MP / MINI_PROGRAM / APP */
    private String appType;
    private Integer verified;
    private Integer status;
}
