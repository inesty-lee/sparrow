package org.clean.system.auth.service;

import cn.hutool.core.lang.tree.Tree;
import com.mybatisflex.core.util.CollectionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.AuthRealmManager;
import org.clean.common.secure.ClientType;
import org.clean.common.secure.SessionUser;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.dto.UsernamePasswordLoginDTO;
import org.clean.system.auth.loginProvider.LoginProvider;
import org.clean.system.auth.service.CaptchaService;
import org.clean.system.auth.vo.TokenVO;
import org.clean.system.auth.vo.UserContextVO;
import org.clean.system.auth.config.StpInterfaceImpl;
import org.clean.system.client.entity.SysClient;
import org.clean.system.client.service.SysClientService;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.menu.service.SysMenuService;
import org.clean.system.role.entity.SysRole;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.clean.system.roleMenu.mapper.SysRoleMenuMapper;
import org.clean.system.userDeptRole.service.SysUserDeptRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class AuthService {

    private final List<LoginProvider> providers;
    private final SysMenuService menuService;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserDeptRoleService userDeptRoleService;
    private final CaptchaService captchaService;
    private final SysClientService clientService;


    public TokenVO login(UserLoginDTO loginDTO) {
        resolveClient(loginDTO);
        // 账号密码登录必须通过图形验证码（防爆破）
        if (loginDTO instanceof UsernamePasswordLoginDTO passwordDTO) {
            captchaService.verify(passwordDTO.getCaptchaId(), passwordDTO.getCaptchaCode());
        }
        return providers.stream()
                .filter(provider -> provider.supports(loginDTO.getLoginType()))
                .findFirst()
                .map(provider -> provider.login(loginDTO))
                .orElseThrow(() -> new IllegalArgumentException("Unsupported login method :" + loginDTO.getClass().getName()));
    }

    /**
     * 解析客户端归属的认证域；未传 clientId 时按旧的 loginType 兼容。
     */
    private void resolveClient(UserLoginDTO loginDTO) {
        if (StringUtils.hasText(loginDTO.getClientId())) {
            SysClient client = clientService.getEnabledByClientId(loginDTO.getClientId());
            if (client == null) {
                throw new BusinessException("客户端不存在或已禁用");
            }
            AuthRealm realm = AuthRealm.fromCode(client.getRealm());
            if (realm == null || realm == AuthRealm.OPEN) {
                throw new BusinessException("客户端权限域配置错误");
            }
            loginDTO.setClientId(client.getClientId());
            loginDTO.setRealm(realm);
            // 租户级客户端由服务端决定租户，忽略前端传入的 tenantCode，防止越权切换
            if (StringUtils.hasText(client.getTenantCode())) {
                loginDTO.setTenantCode(client.getTenantCode());
            }
            return;
        }
        loginDTO.setRealm(loginDTO.getClientType() == ClientType.ADMIN ? AuthRealm.ADMIN : AuthRealm.C);
    }


    /**
     * 获取用户上下文（包含用户信息、权限、菜单）
     * 注意：这里才是查询完整用户信息的地方
     * 根据用户在【当前部门】下的角色返回权限和菜单
     * 同时把权限码列表缓存到 SaSession，供 StpInterface 校验使用
     */
    public UserContextVO getUserContext() {
        SessionUser sessionUser = AuthContextHolder.getUser();
        if (sessionUser == null) {
            throw new IllegalStateException("用户未登录");
        }

        UserContextVO context = new UserContextVO();

        // 1. 从 Session 获取基础用户信息
        context.setUserId(sessionUser.getUserId());
        context.setUsername(sessionUser.getUsername());
        context.setNickname(sessionUser.getNickname());
        context.setRealName(sessionUser.getRealName());
        context.setPhone(sessionUser.getPhone());
        context.setEmail(sessionUser.getEmail());
        context.setAvatar(sessionUser.getAvatar());
        context.setDeptId(sessionUser.getDeptId());
        context.setUserCategory(sessionUser.getUserCategory());
        context.setClientId(sessionUser.getClientId());
        context.setRealm(sessionUser.getRealm());

        AuthRealm realm = AuthRealmManager.currentRealm();
        // 消费者端/公开接口不返回权限和菜单；商家端返回功能权限，但不返回管理后台菜单
        if (realm == AuthRealm.C || realm == AuthRealm.OPEN) {
            context.setPermissions(Collections.emptyList());
            context.setRoleIdList(Collections.emptyList());
            context.setPostIdList(Collections.emptyList());
            context.setMenuList(Collections.emptyList());
            return context;
        }

        fillUserContext(context, sessionUser.getUserId(), sessionUser.getDeptId(), realm == AuthRealm.ADMIN);

        // 2. 把权限码缓存到 SaSession，供 Sa-Token 的 StpInterface 校验使用
        AuthContextHolder.setPermissions(context.getPermissions());

        return context;
    }

    /**
     * 根据部门重新获取用户菜单（用于部门切换后刷新菜单）
     */
    public List<Tree<Long>> reloadMenuByDept(Long userId, Long deptId) {
        List<Long> roleIdList = getRoleIdListByUserAndDept(userId, deptId);
        List<Long> menuIdList = roleMenuMapper.listMenuIdsByRoleIds(roleIdList);
        return menuService.listMenuTreeByIds(menuIdList);
    }

    /**
     * 查询用户权限码列表（按 userId + deptId）
     * 供部门切换时刷新 SaSession 权限缓存使用
     */
    public List<String> listPermissions(Long userId, Long deptId) {
        List<Long> roleIdList = getRoleIdListByUserAndDept(userId, deptId);
        return getPermList(roleIdList);
    }

    /**
     * 填充用户上下文（根据用户所在部门获取权限）
     *
     * @param loadMenus 是否加载管理后台菜单；商家端只加载权限，不加载菜单
     */
    private void fillUserContext(UserContextVO context, Long userId, Long deptId, boolean loadMenus) {
        List<Long> roleIdList = getRoleIdListByUserAndDept(userId, deptId);
        context.setRoleIdList(roleIdList);

        List<String> permissions = getPermList(roleIdList);
        context.setPermissions(permissions);

        if (!loadMenus) {
            context.setMenuList(Collections.emptyList());
            return;
        }
        List<Long> menuIdList = roleMenuMapper.listMenuIdsByRoleIds(roleIdList);
        List<Tree<Long>> menuTree = menuService.listMenuTreeByIds(menuIdList);
        context.setMenuList(menuTree);
    }

    /**
     * 根据用户和部门查询角色ID列表
     */
    private List<Long> getRoleIdListByUserAndDept(Long userId, Long deptId) {
        List<Long> roleIds = userDeptRoleService.getRoleIdsByUserAndDept(userId, deptId);
        if (CollectionUtil.isNotEmpty(roleIds)) {
            return roleIds;
        }
        return Collections.emptyList();
    }

    /**
     * 查询用户权限标识列表
     */
    private List<String> getPermList(List<Long> roleIds) {
        if (CollectionUtil.isNotEmpty(roleIds)) {
            // 超级管理员返回通配符 *，与 StpInterfaceImpl 的查库兜底保持一致；
            // 否则会话缓存的权限列表会让超管失去通配权限（受影响：数据脱敏可见性等 * 判定）
            boolean superAdmin = SysRole.create()
                    .where(SysRole::getId).in(roleIds)
                    .list().stream()
                    .map(SysRole::getRoleCode)
                    .anyMatch(code -> StpInterfaceImpl.SUPER_ADMIN_ROLE_CODE.equalsIgnoreCase(code));
            if (superAdmin) {
                return List.of("*");
            }
            List<Long> menuIds = SysRoleMenu.create()
                    .where(SysRoleMenu::getRoleId).in(roleIds)
                    .list()
                    .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(menuIds)) {
                return SysMenu.create()
                        .where(SysMenu::getId).in(menuIds)
                        .list().stream().map(SysMenu::getPermission).filter(StringUtils::hasLength).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }
}
