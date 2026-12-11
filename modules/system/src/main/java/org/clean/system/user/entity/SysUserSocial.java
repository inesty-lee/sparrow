package org.clean.system.user.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 第三方身份绑定（微信等）。
 * <p>openId 按应用隔离，unionId 在同一开放平台下统一；
 * 一个平台账号可以绑定多个应用，因此使用独立绑定表而不是 sys_user 单列。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_user_social")
public class SysUserSocial extends BaseEntityWithoutTenant<SysUserSocial> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Schema(description = "平台账号ID")
    private Long userId;

    @Schema(description = "第三方平台: WECHAT")
    private String provider;

    @Schema(description = "应用类型: MINI_PROGRAM/MP/APP")
    private String appType;

    @Schema(description = "第三方应用AppId")
    private String appId;

    @Schema(description = "应用内用户唯一标识")
    private String openId;

    @Schema(description = "开放平台统一标识")
    private String unionId;

    @Schema(description = "第三方昵称")
    private String nickname;

    @Schema(description = "第三方头像")
    private String avatar;

    @Schema(description = "绑定时间")
    private LocalDateTime bindTime;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
}
