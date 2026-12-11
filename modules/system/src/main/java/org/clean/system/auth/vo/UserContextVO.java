package org.clean.system.auth.vo;

import cn.hutool.core.lang.tree.Tree;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 用户上下文信息（登录成功后返回的完整用户信息）
 */
@Data
@Schema(description = "用户上下文信息")
public class UserContextVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // ==================== 用户基础信息 ====================
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "账号类型: PLATFORM/B/C")
    private String userCategory;

    @Schema(description = "客户端标识")
    private String clientId;

    @Schema(description = "认证域: admin/b/c")
    private String realm;

    // ==================== 权限相关信息 ====================
    @Schema(description = "权限标识列表")
    private List<String> permissions;

    @Schema(description = "角色ID列表")
    private List<Long> roleIdList;

    @Schema(description = "岗位ID列表")
    private List<Long> postIdList;

    // ==================== 菜单信息 ====================
    @Schema(description = "用户菜单树")
    private List<Tree<Long>> menuList;

    @Schema(description = "登录部门")
    private Long deptId;

}
