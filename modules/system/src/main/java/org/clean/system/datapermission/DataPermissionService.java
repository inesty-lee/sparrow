package org.clean.system.datapermission;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.common.secure.DataPermissionScope;
import org.clean.common.secure.SessionUser;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.role.entity.SysRole;
import org.clean.system.role.entity.SysRoleDept;
import org.clean.system.role.enums.DataScopeEnum;
import org.clean.system.role.mapper.SysRoleDeptMapper;
import org.clean.system.role.mapper.SysRoleMapper;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.clean.system.roleMenu.mapper.SysRoleMenuMapper;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;
import org.clean.system.userDeptRole.mapper.SysUserDeptRoleMapper;
import org.clean.system.userRole.entity.SysUserRole;
import org.clean.system.userRole.mapper.SysUserRoleMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 数据权限服务
 * 根据用户在【当前部门】下角色的数据范围(dataScope)计算用户的数据权限
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataPermissionService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysUserDeptRoleMapper userDeptRoleMapper;
    private final SysRoleDeptMapper roleDeptMapper;
    private final SysDeptMapper deptMapper;
    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    /**
     * 加载用户的数据权限到上下文
     * 根据用户在【当前部门】下角色的dataScope计算最终权限
     * @param userId 用户ID
     */
    public void loadDataPermission(Long userId) {
        if (userId == null) {
            return;
        }

        // 设置当前用户ID
        DataPermissionContextHolder.setCurrentUserId(userId);

        // 获取当前用户的部门ID
        SessionUser sessionUser = AuthContextHolder.getUser();
        Long deptId = sessionUser.getDeptId();
        if (null == deptId) {
            log.debug("用户[{}]没有分配部门数据，无法登录", userId);
            return;
        }
        DataPermissionContextHolder.setCurrentUserDeptId(deptId);

        List<SysUserDeptRole> userRoles = userDeptRoleMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserDeptRole::getUserId, userId).eq(SysUserDeptRole::getDeptId, deptId)
        );

        if (CollectionUtils.isEmpty(userRoles)) {
            log.debug("用户[{}]在当前部门[{}]下没有分配角色", userId, deptId);
            return;
        }

        List<Long> roleIds = userRoles.stream()
                .map(SysUserDeptRole::getRoleId)
                .distinct()
                .toList();

        // 查询角色详情（包含dataScope）
        List<SysRole> roles = roleMapper.selectListByIds(roleIds);

        if (CollectionUtils.isEmpty(roles)) {
            log.debug("用户[{}]的角色信息不存在", userId);
            return;
        }

        // 计算数据权限
        calculateDataPermission(userId, roles);
    }

    /**
     * 根据角色的dataScope计算数据权限
     * 规则：
     * 1. 如果任一角色有ALL权限，则拥有全部数据权限
     * 2. 否则合并所有角色的数据权限

     * 各种组合情况
     *   角色组合                              最终权限
     * 全部 + 任意其他                         全部数据
     * 本部门及下级 + 本部门                    本部门及下级
     * 本部门 + 仅本人                         本部门
     * 自定义(部门A) + 自定义(部门B)             部门A + 部门B（合并）
     * 仅本人 + 仅本人                         仅本人
     *
     */
    private void calculateDataPermission(Long userId, List<SysRole> roles) {
        Set<Long> deptIds = new HashSet<>();
        boolean hasAll = false;
        boolean hasSelfOnly = false;

        for (SysRole role : roles) {
            DataScopeEnum dataScope = role.getDataScope();
            if (dataScope == null) {
                // 没有配置dataScope，默认为CUSTOM
                dataScope = DataScopeEnum.CUSTOM;
            }

            switch (dataScope) {
                case ALL -> {
                    hasAll = true;
                    log.debug("用户[{}]的角色[{}]拥有全部数据权限", userId, role.getRoleName());
                }
                case DEPT -> {
                    // 本部门数据
                    Long currentDeptId = DataPermissionContextHolder.getCurrentUserDeptId();
                    if (currentDeptId != null) {
                        deptIds.add(currentDeptId);
                    }
                    log.debug("用户[{}]的角色[{}]拥有本部门数据权限", userId, role.getRoleName());
                }
                case DEPT_AND_CHILD -> {
                    // 本部门及下级数据
                    Long currentDeptId = DataPermissionContextHolder.getCurrentUserDeptId();
                    if (currentDeptId != null) {
                        deptIds.add(currentDeptId);
                        deptIds.addAll(findAllChildDeptIds(currentDeptId));
                    }
                    log.debug("用户[{}]的角色[{}]拥有本部门及下级数据权限", userId, role.getRoleName());
                }
                case SELF -> {
                    // 仅本人数据
                    hasSelfOnly = true;
                    log.debug("用户[{}]的角色[{}]仅拥有本人数据权限", userId, role.getRoleName());
                }
                case CUSTOM -> {
                    // 自定义部门
                    List<Long> customDeptIds = loadRoleCustomDeptIds(role.getId());
                    deptIds.addAll(customDeptIds);
                    // 自定义部门也包含其子部门
                    for (Long deptId : new ArrayList<>(customDeptIds)) {
                        deptIds.addAll(findAllChildDeptIds(deptId));
                    }
                    log.debug("用户[{}]的角色[{}]拥有自定义部门数据权限: {}", userId, role.getRoleName(), customDeptIds);
                }
            }
        }

        // 设置数据权限上下文
        if (hasAll) {
            DataPermissionContextHolder.setAllPermission(true);
            DataPermissionContextHolder.setSelfOnly(false);
        } else if (!deptIds.isEmpty()) {
            // 有部门权限，设置部门ID列表
            DataPermissionContextHolder.setDeptIds(new ArrayList<>(deptIds));
            DataPermissionContextHolder.setSelfOnly(false);
            log.debug("用户[{}]的数据权限部门: {}", userId, deptIds);
        } else if (hasSelfOnly) {
            // 仅本人数据权限
            DataPermissionContextHolder.setSelfOnly(true);
            log.debug("用户[{}]仅拥有本人数据权限", userId);
        } else {
            // 没有任何数据权限
            log.debug("用户[{}]没有配置数据权限", userId);
        }
    }

    /**
     * 加载角色的自定义部门ID列表
     */
    private List<Long> loadRoleCustomDeptIds(Long roleId) {
        List<SysRoleDept> roleDeptList = roleDeptMapper.selectListByQuery(
                QueryWrapper.create().eq(SysRoleDept::getRoleId, roleId)
        );
        if (CollectionUtils.isEmpty(roleDeptList)) {
            return Collections.emptyList();
        }
        return roleDeptList.stream()
                .map(SysRoleDept::getDeptId)
                .distinct()
                .toList();
    }

    /**
     * 查询部门的所有子部门ID
     */
    private List<Long> findAllChildDeptIds(Long parentId) {
        List<Long> result = new ArrayList<>();
        List<SysDept> children = deptMapper.selectListByQuery(
                QueryWrapper.create().eq(SysDept::getParentId, parentId)
        );

        if (!CollectionUtils.isEmpty(children)) {
            for (SysDept child : children) {
                result.add(child.getId());
                result.addAll(findAllChildDeptIds(child.getId()));
            }
        }

        return result;
    }

    /**
     * 解析指定菜单对当前用户应生效的“角色-菜单”数据范围
     * <p>
     * 找出用户在【当前部门】下的角色中，sys_role_menu 上为该菜单显式配置了 data_scope 的记录，
     * 按与角色全局范围相同的合并规则计算（任一 ALL 则全部；否则合并部门；无部门时仅本人）。
     * 没有任何角色为该菜单配置范围时返回 null，沿用登录会话按角色计算的范围。
     *
     * @return null 表示不生成请求级覆盖
     */
    public DataPermissionScope resolveMenuDataScope(Long menuId) {
        if (menuId == null) {
            return null;
        }
        Long userId = getCurrentUserId();
        Long deptId = getCurrentUserDeptId();
        if (userId == null || deptId == null) {
            return null;
        }
        // 当前用户在【当前部门】下分配的角色
        List<Long> roleIds = userDeptRoleMapper.selectListByQuery(
                        QueryWrapper.create()
                                .eq(SysUserDeptRole::getUserId, userId)
                                .eq(SysUserDeptRole::getDeptId, deptId))
                .stream().map(SysUserDeptRole::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            log.debug("解析菜单[{}]数据范围：用户[{}]在当前部门[{}]下无角色，跳过", menuId, userId, deptId);
            return null;
        }
        // 这些角色为该菜单显式配置的数据范围
        List<SysRoleMenu> scopedMenus = roleMenuMapper.selectListByQuery(
                QueryWrapper.create()
                        .where(SysRoleMenu::getRoleId).in(roleIds)
                        .and(SysRoleMenu::getMenuId).eq(menuId)
                        .and(SysRoleMenu::getDataScope).isNotNull());
        if (scopedMenus.isEmpty()) {
            log.debug("解析菜单[{}]数据范围：角色{} 均未配置范围，沿用角色全局", menuId, roleIds);
            return null;
        }
        log.debug("解析菜单[{}]数据范围：命中角色-菜单范围 {} 条", menuId, scopedMenus.size());
        return combineMenuScopes(scopedMenus);
    }

    /**
     * 合并多个角色对同一菜单配置的范围（与角色全局范围合并规则一致）
     * 规则：任一 ALL → 全部；否则合并各角色部门（本部门及下级）；无部门集合时若有 SELF → 仅本人
     */
    private DataPermissionScope combineMenuScopes(List<SysRoleMenu> scopedMenus) {
        Set<Long> deptIds = new HashSet<>();
        boolean hasAll = false;
        boolean hasSelfOnly = false;
        Long deptId = getCurrentUserDeptId();
        for (SysRoleMenu scopedMenu : scopedMenus) {
            DataScopeEnum scope = scopedMenu.getDataScope();
            if (scope == null) {
                continue;
            }
            switch (scope) {
                case ALL -> hasAll = true;
                case SELF -> hasSelfOnly = true;
                case DEPT -> {
                    if (deptId != null) {
                        deptIds.add(deptId);
                    }
                }
                case DEPT_AND_CHILD -> {
                    if (deptId != null) {
                        deptIds.add(deptId);
                        deptIds.addAll(findAllChildDeptIds(deptId));
                    }
                }
                case CUSTOM -> log.warn("角色[{}]对菜单[{}]配置了自定义范围，菜单级暂不支持，忽略",
                        scopedMenu.getRoleId(), scopedMenu.getMenuId());
            }
        }
        if (hasAll) {
            return DataPermissionScope.all();
        }
        if (!deptIds.isEmpty()) {
            return DataPermissionScope.ofDeptIds(new ArrayList<>(deptIds));
        }
        if (hasSelfOnly) {
            return DataPermissionScope.selfOnly();
        }
        return null;
    }

    /**
     * 获取当前用户ID（优先登录时缓存，其次当前会话用户）
     */
    private Long getCurrentUserId() {
        Long userId = DataPermissionContextHolder.getCurrentUserId();
        if (userId == null) {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                userId = user.getUserId();
            }
        }
        return userId;
    }

    /**
     * 获取当前用户的部门ID（优先登录时缓存，其次当前会话用户）
     */
    private Long getCurrentUserDeptId() {
        Long deptId = DataPermissionContextHolder.getCurrentUserDeptId();
        if (deptId == null) {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                deptId = user.getDeptId();
            }
        }
        return deptId;
    }

    /**
     * 检查用户是否拥有全部数据权限
     * @deprecated 已由calculateDataPermission内部处理
     */
    @Deprecated
    public boolean hasAllDataPermission(Long userId) {
        if (userId == null) {
            return false;
        }

        List<SysUserRole> userRoles = userRoleMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserRole::getUserId, userId)
        );

        if (CollectionUtils.isEmpty(userRoles)) {
            return false;
        }

        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .distinct()
                .toList();

        List<SysRole> roles = roleMapper.selectListByIds(roleIds);
        for (SysRole role : roles) {
            if (role.getDataScope() == DataScopeEnum.ALL) {
                return true;
            }
        }
        return false;
    }
}
