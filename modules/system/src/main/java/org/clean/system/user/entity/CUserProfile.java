package org.clean.system.user.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * C 端用户档案（与平台账号一对一）。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("c_user_profile")
public class CUserProfile extends BaseEntityWithoutTenant<CUserProfile> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.None)
    @Schema(description = "平台账号ID")
    private Long userId;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "生日")
    private LocalDate birthday;

    @Schema(description = "会员等级")
    private String memberLevel;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "默认地址ID")
    private Long defaultAddressId;

    @Schema(description = "注册来源: PHONE/WECHAT/ADMIN")
    private String registerSource;

    @Schema(description = "营销授权: 0-否, 1-是")
    private Integer marketingOptIn;
}
