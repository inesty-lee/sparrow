package org.clean.system.role.dto;

import lombok.Data;

import java.util.List;

/**
 * 复制角色参数：以 sourceRoleId 角色为蓝本新建角色，
 * 新角色基本信息 + 最终生效的菜单权限（前端在源角色权限基础上调整后的勾选结果）
 */
@Data
public class RoleCopyDTO {
    /**
     * 被复制的源角色ID
     */
    private Long sourceRoleId;
    /**
     * 新角色名称
     */
    private String roleName;
    /**
     * 新角色编码
     */
    private String roleCode;
    /**
     * 新角色备注
     */
    private String roleDesc;
    /**
     * 新角色菜单权限ID集合（含父级半选ID与按钮ID，与角色授权保存格式一致）
     */
    private List<Long> menuIds;
}
