package org.clean.system.user.entity;


import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_user")
public class SysUser extends BaseEntityWithoutTenant<SysUser> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    private Long id;

    @Schema(description = "账号主租户（平台账号可忽略，商家归属见 b_user_membership）")
    private Long tenantId;

    @Schema(description = "账号类型: PLATFORM-平台, B-B端, C-C端")
    private UserCategoryEnum userCategory;

    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码")
    private String password;
    @Schema(description = "手机号")
    private String phone;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "真实名称")
    private String realName;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "unionId")
    private String unionId;
    @Schema(description = "openId")
    private String openId;

    @Schema(description = "1-正常,2-禁用")
    private SysUserStateEnum state;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    @Schema(description = "连续登录失败次数")
    private Integer loginFailCount = 0;
    @Schema(description = "锁定截止时间，为空表示未锁定")
    private LocalDateTime lockUntil;

}