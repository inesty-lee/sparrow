package org.clean.system.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class UserSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 30, message = "用户名长度必须在2-30个字符之间")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 32, message = "密码长度必须在8-32个字符之间")
    @Schema(description = "密码：8-32位，需同时包含字母和数字")
    private String password;

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实名称")
    private String realName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "账号类型: PLATFORM/B/C，管理后台仅允许 PLATFORM/B")
    private UserCategoryEnum userCategory;

    @Schema(description = "状态: 0-禁用, 1-正常")
    private SysUserStateEnum state = SysUserStateEnum.ENABLE;

    @Schema(description = "角色ID列表")
    private List<Long> roleIds;

    @Schema(description = "部门ID列表")
    private List<Long> deptIds;

    @Schema(description = "岗位ID列表")
    private List<Long> postIds;

    @Schema(description = "备注")
    private String remark;
}
