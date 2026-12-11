package org.clean.system.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 邀请已有平台账号加入当前商家。
 */
@Data
public class InviteUserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "已注册账号的手机号")
    private String phone;

    @NotEmpty(message = "请选择要加入的部门")
    @Schema(description = "加入的部门ID列表，决定归属商家")
    private List<Long> deptIds;

    @Schema(description = "角色ID列表")
    private List<Long> roleIds;

    @Schema(description = "岗位ID列表")
    private List<Long> postIds;
}
