package org.clean.system.datapermission;

import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.menu.mapper.SysMenuMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 请求 → 菜单 定位器
 * <p>
 * 读取 sys_menu 中 type='menu'（页面行）且 api 非空的记录，按 Ant 通配把后端查询请求
 * 映射到菜单。api 支持逗号分隔多个路径模式。
 * 定位出的菜单用于查询该菜单在“角色-菜单(sys_role_menu.data_scope)”上配置的数据范围。
 * 启动时加载一次，菜单保存/更新/删除后由调用方触发 reload 热更新。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MenuRequestResolver {

    private final SysMenuMapper menuMapper;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private volatile List<MenuRequestRule> rules = List.of();

    @PostConstruct
    public void init() {
        reload();
    }

    /**
     * 重新加载请求→菜单 定位规则
     */
    public synchronized void reload() {
        List<SysMenu> menus = menuMapper.selectListByQuery(
                QueryWrapper.create()
                        .where(SysMenu::getType).eq("menu")
                        .and(SysMenu::getApi).isNotNull()
                        .and(SysMenu::getApi).ne("")
        );
        List<MenuRequestRule> newRules = new ArrayList<>();
        for (SysMenu menu : menus) {
            String api = menu.getApi();
            if (!StringUtils.hasText(api)) {
                continue;
            }
            for (String pattern : api.split(",")) {
                String trim = pattern.trim();
                if (StringUtils.hasText(trim)) {
                    newRules.add(new MenuRequestRule(trim, menu.getId()));
                }
            }
        }
        this.rules = newRules;
        log.info("请求→菜单 定位规则加载完成，共 {} 条", newRules.size());
    }

    /**
     * 匹配请求路径命中的菜单ID，未命中返回 null
     */
    public Long matchMenuId(String requestPath) {
        if (!StringUtils.hasText(requestPath)) {
            return null;
        }
        for (MenuRequestRule rule : rules) {
            if (pathMatcher.match(rule.apiPattern, requestPath)) {
                return rule.menuId;
            }
        }
        return null;
    }

    /**
     * 菜单定位规则项
     */
    @RequiredArgsConstructor
    public static class MenuRequestRule {
        /** 接口路径 Ant 通配模式 */
        private final String apiPattern;
        /** 命中后对应的菜单ID */
        private final Long menuId;
    }
}
