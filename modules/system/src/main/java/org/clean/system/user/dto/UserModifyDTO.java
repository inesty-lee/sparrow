package org.clean.system.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class UserModifyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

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

    @Schema(description = "账号类型: PLATFORM/B/C")
    private UserCategoryEnum userCategory;

    @Schema(description = "状态: 0-禁用, 1-正常")
    private SysUserStateEnum state;

    @Schema(description = "角色ID列表")
    private List<Long> roleIds;

    @Schema(description = "部门ID列表")
    private List<Long> deptIds;

    @Schema(description = "岗位ID列表")
    private List<Long> postIds;

    @Schema(description = "备注")
    private String remark;
}
