package org.clean.system.auth.config;

import cn.dev33.satoken.stp.StpInterface;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.SessionUser;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.role.entity.SysRole;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;
import org.clean.system.userRole.entity.SysUserRole;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Sa-Token 权限认证数据源
 * <p>
 * 优先从 SaSession 读取登录/部门切换时缓存的权限码列表（不查库）；
 * 会话中无缓存时（如应用重启后的存量会话）按「用户在当前部门下的角色」查库兜底，
 * 超级管理员（role_code = SUPER_ADMIN）返回通配符 *，拥有全部权限。
 */
@Component
@Slf4j
public class StpInterfaceImpl implements StpInterface {

    /** 超级管理员角色编码（拥有通配符 * 全部权限），与 sys_menu 种子数据保持一致 */
    public static final String SUPER_ADMIN_ROLE_CODE = "SUPER_ADMIN";

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 管理端与商家端使用 RBAC 权限；消费者端/公开接口不加载
        AuthRealm realm = AuthRealm.fromLoginType(loginType);
        if (realm == AuthRealm.C || realm == AuthRealm.OPEN) {
            return Collections.emptyList();
        }
        try {
            // 1. 优先读取 SaSession 缓存（登录 user-info 接口 / 部门切换时写入）
            List<String> cached = AuthContextHolder.getPermissions(realm, String.valueOf(loginId));
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
            // 2. 无缓存时查库兜底（按当前部门下的部门级角色计算）
            return loadPermissions(Long.parseLong(String.valueOf(loginId)), realm);
        } catch (Exception e) {
            log.error("获取用户权限失败, loginId={}", loginId, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        AuthRealm realm = AuthRealm.fromLoginType(loginType);
        if (realm == AuthRealm.C || realm == AuthRealm.OPEN) {
            return Collections.emptyList();
        }
        try {
            return loadRoleCodes(Long.parseLong(String.valueOf(loginId)), realm);
        } catch (Exception e) {
            log.error("获取用户角色失败, loginId={}", loginId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 查库加载权限：用户在当前部门下的角色 -> 菜单权限标识；超管返回通配符
     */
    private List<String> loadPermissions(Long userId, AuthRealm realm) {
        List<Long> roleIds = loadRoleIds(userId, realm);
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<SysRole> roles = SysRole.create()
                .where(SysRole::getId).in(roleIds).list();
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode).filter(Objects::nonNull).toList();
        if (roleCodes.stream().anyMatch(code -> SUPER_ADMIN_ROLE_CODE.equalsIgnoreCase(code))) {
            return List.of("*");
        }

        List<Long> menuIds = SysRoleMenu.create()
                .where(SysRoleMenu::getRoleId).in(roleIds).list()
                .stream().map(SysRoleMenu::getMenuId).distinct().toList();
        if (menuIds.isEmpty()) {
            return Collections.emptyList();
        }
        return SysMenu.create()
                .where(SysMenu::getId).in(menuIds).list()
                .stream().map(SysMenu::getPermission)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private List<String> loadRoleCodes(Long userId, AuthRealm realm) {
        List<Long> roleIds = loadRoleIds(userId, realm);
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return SysRole.create()
                .where(SysRole::getId).in(roleIds).list()
                .stream().map(SysRole::getRoleCode)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * 加载用户角色ID：优先取当前部门下的部门级角色，无则回退全局角色
     */
    private List<Long> loadRoleIds(Long userId, AuthRealm realm) {
        SessionUser sessionUser = AuthContextHolder.getUser(realm, String.valueOf(userId));
        // 兼容历史消费者会话：未标记 realm 且 clientType 非 admin 时不加载管理角色
        if (realm == AuthRealm.ADMIN && sessionUser != null && sessionUser.getRealm() == null
                && sessionUser.getClientType() != null
                && !"admin".equals(sessionUser.getClientType())) {
            return Collections.emptyList();
        }
        // 部门级角色（优先）
        if (sessionUser != null && sessionUser.getDeptId() != null) {
            List<Long> deptRoleIds = SysUserDeptRole.create()
                    .where(SysUserDeptRole::getUserId).eq(userId)
                    .and(SysUserDeptRole::getDeptId).eq(sessionUser.getDeptId())
                    .list()
                    .stream().map(SysUserDeptRole::getRoleId).distinct().toList();
            if (!deptRoleIds.isEmpty()) {
                return deptRoleIds;
            }
        }
        // 全局角色（兜底，兼容尚未配置部门级角色的存量用户）
        return SysUserRole.create()
                .where(SysUserRole::getUserId).eq(userId).list()
                .stream().map(SysUserRole::getRoleId).distinct().toList();
    }
}
