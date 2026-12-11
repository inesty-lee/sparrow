package org.clean.system.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.common.annotation.Desensitize;
import org.clean.common.enums.DesensitizeType;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "用户视图对象")
public class UserVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    @Desensitize(type = DesensitizeType.PHONE)
    private String phone;

    @Schema(description = "邮箱")
    @Desensitize(type = DesensitizeType.EMAIL)
    private String email;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实名称")
    private String realName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "账号类型: PLATFORM/B/C")
    private UserCategoryEnum userCategory;

    @Schema(description = "状态: 0-禁用, 1-正常")
    private SysUserStateEnum state;

    @Schema(description = "部门ID列表")
    private List<Long> deptIds;

    @Schema(description = "部门名称列表")
    private List<String> deptNames;

    @Schema(description = "岗位ID列表")
    private List<Long> postIds;

    @Schema(description = "岗位名称列表")
    private List<String> postNames;

    @Schema(description = "角色ID列表")
    private List<Long> roleIds;

    @Schema(description = "角色名称列表")
    private List<String> roleNames;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "备注")
    private String remark;
}
