package org.clean.system.role.service;


import com.mybatisflex.core.paginate.Page;
import org.clean.system.role.dto.GrantDataPermissionDTO;
import org.clean.system.role.dto.GrantPermissionDTO;
import org.clean.system.role.dto.RoleCopyDTO;
import org.clean.system.role.dto.RoleMenuScopeDTO;
import org.clean.system.role.entity.SysRole;

import java.util.List;
import java.util.Map;


public interface SysRoleService {
    /**
     * 添加角色
     */
    void addRole(SysRole role);
    /**
     * 更新角色
     */
    void updateRole(SysRole role);
    /**
     * 删除角色
     */
    void deleteRole(long roleId);
    /**
     * 获取角色列表
     */
    List<SysRole> listRole();
    /**
     * 分页获取角色
     */
    Page<SysRole> pageSysRole(Page<SysRole> page, SysRole role);
    /**
     * 给角色赋予权限
     */
    void grantPermissionToRole(GrantPermissionDTO dto);
    /**
     * 复制角色（新角色信息 + 源角色的数据范围/部门权限/菜单权限），返回新角色ID
     */
    Long copyRole(RoleCopyDTO dto);

    // ==================== 数据权限 ====================

    /**
     * 授予角色菜单数据权限
     */
    void grantRoleMenu(GrantDataPermissionDTO dto);

    /**
     * 查询角色的菜单权限ID
     */
    List<Long> getRoleMenuIds(Long roleId);

    /**
     * 查询角色在各页面菜单(type='menu')上的数据范围；
     * 每条包含 menuId、完整菜单路径 name、dataScope 编码
     */
    List<Map<String, Object>> getRoleMenuScopes(Long roleId);

    /**
     * 保存角色-菜单数据范围：仅更新已授权菜单上配置的范围（删旧插新）
     */
    void saveRoleMenuScopes(RoleMenuScopeDTO dto);

    /**
     * 授予角色区域数据权限
     */
    void grantRoleArea(GrantDataPermissionDTO dto);

    /**
     * 查询角色的区域权限ID
     */
    List<Long> getRoleAreaIds(Long roleId);

    /**
     * 授予角色部门数据权限并更新数据范围
     */
    void grantRoleDept(GrantDataPermissionDTO dto);

    /**
     * 查询角色的部门权限ID
     */
    List<Long> getRoleDeptIds(Long roleId);

    /**
     * 查询角色的数据范围
     */
    Integer getDataScope(Long roleId);

    /**
     * 授予角色岗位数据权限
     */
    void grantRolePost(GrantDataPermissionDTO dto);

    /**
     * 查询角色的岗位权限ID
     */
    List<Long> getRolePostIds(Long roleId);

}
