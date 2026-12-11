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
@Table("sys_wechat_fan")
public class SysWechatFan extends BaseEntityWithoutTenant<SysWechatFan> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private String openId;
    private String unionId;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String city;
    private String province;
    private String country;
    private String language;
    private Integer subscribeStatus;
    private LocalDateTime subscribeTime;
    private String tagIds;
}
