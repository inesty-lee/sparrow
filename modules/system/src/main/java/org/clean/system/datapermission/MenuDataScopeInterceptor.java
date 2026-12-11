package org.clean.system.datapermission;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.common.secure.DataPermissionScope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 角色-菜单数据权限拦截器
 * <p>
 * 请求进入前定位命中的菜单，若当前用户在“角色-菜单(sys_role_menu.data_scope)”
 * 上为该菜单配置了数据范围，则解析为请求级 {@link DataPermissionScope} 写入线程上下文
 * （优先级高于角色全局范围），请求结束后清理。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MenuDataScopeInterceptor implements HandlerInterceptor {

    private final MenuRequestResolver menuRequestResolver;
    private final DataPermissionService dataPermissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (StringUtils.hasText(contextPath) && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        Long menuId = menuRequestResolver.matchMenuId(path);
        if (menuId == null) {
            log.debug("请求[{}]未命中任何 type=menu 页面行 api，菜单数据范围不生效（沿用角色范围）", path);
            return true;
        }
        DataPermissionScope scope = dataPermissionService.resolveMenuDataScope(menuId);
        if (scope == null) {
            log.debug("请求[{}]命中菜单[{}]，但当前用户在该菜单上没有配置角色-菜单范围，沿用角色范围", path, menuId);
            return true;
        }
        DataPermissionContextHolder.setMenuScope(scope);
        log.info("请求[{}]命中菜单[{}]的角色-菜单数据范围，应用请求级数据权限: {}", path, menuId, scope);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        DataPermissionContextHolder.clearMenuScope();
    }
}
