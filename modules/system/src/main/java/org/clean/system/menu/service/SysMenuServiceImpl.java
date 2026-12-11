package org.clean.system.menu.service;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.datapermission.MenuRequestResolver;
import org.clean.system.menu.dto.MenuAddDTO;
import org.clean.system.menu.dto.MenuUpdateDTO;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.menu.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.clean.system.menu.entity.table.SysMenuTableDef.SYS_MENU;

@Service
@RequiredArgsConstructor
@Slf4j
public class SysMenuServiceImpl implements SysMenuService {

    private final SysMenuMapper menuMapper;
    private final MenuRequestResolver menuRequestResolver;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMenu(MenuAddDTO menuDTO) {
        log.info("保存菜单DTO: {}", menuDTO);
        SysMenu menu = SysMenu.create()
                .setParentId(menuDTO.getParentId())
                .setType("menu")
                .setName(menuDTO.getName())
                .saveOpt().orElseThrow(() -> new BusinessException("菜单保存失败"));
        // 请求→菜单 定位规则可能变化，热更新
        menuRequestResolver.reload();
        return menu.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(MenuUpdateDTO dto) {
        log.info("更新菜单DTO: {}", dto);
        
        // 检查菜单是否存在
        SysMenu menu = menuMapper.selectOneById(dto.getId());
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }
        if (dto.getParentId() == null) {
            dto.setParentId(0L);
        }
        menu.setParentId(dto.getParentId());
        menu.setType(dto.getMeta().getType());
        menu.setName(dto.getName());
        menu.setRedirect(dto.getRedirect());
        menu.setComponent(dto.getComponent());
        menu.setPermission(dto.getPermission());
        menu.setPath(dto.getPath());

        menu.setApi(dto.getMeta().getApi());
        menu.setIcon(dto.getMeta().getIcon());
        menu.setHidden(dto.getMeta().isHidden());
        menu.setHiddenBreadcrumb(dto.getMeta().isHiddenBreadcrumb());
        menu.setFullPage(dto.getMeta().isFullPage());
        menu.setWeight(dto.getMeta().getWeight());
        menu.setTag(dto.getMeta().getTag());

        boolean success = menu.updateById();
        if (!success) {
            throw new BusinessException("菜单更新失败");
        }

        log.info("菜单更新成功，ID: {}", dto.getId());
        // 请求→菜单 定位规则可能变化，热更新
        menuRequestResolver.reload();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMenuByIds(ArrayList<Long> ids) {
        log.info("删除菜单: {}", ids);
        
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择需要删除的菜单");
        }
        
        // 检查是否有子菜单
        for (Long id : ids) {
            long childCount = menuMapper.selectCountByQuery(
                QueryWrapper.create().where(SYS_MENU.PARENT_ID.eq(id))
            );
            if (childCount > 0) {
                SysMenu menu = menuMapper.selectOneById(id);
                throw new BusinessException(
                    String.format("菜单[%s]存在子菜单，请先删除子菜单", 
                    menu != null ? menu.getName() : id)
                );
            }
        }
        
        // 删除菜单（逻辑删除）
        // 注意：由于 BaseEntity 中有 version 乐观锁字段，需要先查询出实体再删除
        List<SysMenu> menusToDelete = menuMapper.selectListByIds(ids);
        if (menusToDelete.isEmpty()) {
            log.warn("删除失败：没有找到要删除的菜单");
            throw new BusinessException("删除失败：菜单不存在");
        }
        
        int count = 0;
        for (SysMenu menu : menusToDelete) {
            // 使用实体对象删除，会自动带上 version 条件
            boolean success = menu.removeById();
            if (success) {
                count++;
            }
        }
        log.info("执行删除SQL，影响行数: {}", count);
        
        // 删除角色菜单关联（物理删除）
        if (count > 0) {
            // 注意：这里需要物理删除关联表数据，因为 sys_role_menu 表没有 deleted 字段
            // TODO: 待 SysRoleMenu 实体类创建后再实现
        }
        
        log.info("删除菜单成功，删除数量: {}", count);
        if (count > 0) {
            // 请求→菜单 定位规则可能变化，热更新
            menuRequestResolver.reload();
        }
    }

    @Override
    public List<Tree<Long>> listMenuTreeByIds(List<Long> ids) {
        // 用户可能尚未分配任何角色/菜单（如新导入用户），空列表直接返回空菜单树，
        // 否则 selectListByIds 会抛 "primaryValues 数组不能为 null 值或者空元素"，
        // 导致登录后的 user-info 接口 500
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        // 查询数据库中的所有菜单
        List<SysMenu> menus = menuMapper.selectListByIds(ids);
        return buildMenuTree(menus);
    }

    @Override
    public List<Tree<Long>> listAllMenuTree(Long parentId) {
        // 查询数据库中的所有菜单
        List<SysMenu> menus = menuMapper.selectAll();
        return buildMenuTree(menus);
    }

    /**
     * 构建菜单树
     */
    private List<Tree<Long>> buildMenuTree(List<SysMenu> menus) {
        // 配置
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("id");
        treeNodeConfig.setParentIdKey("parentId");
        treeNodeConfig.setNameKey("name");
        treeNodeConfig.setChildrenKey("children");

        // 转换为Tree节点
        return TreeUtil.build(menus, 0L, treeNodeConfig, (menu, treeNode) -> {
            treeNode.setId(menu.getId());
            treeNode.setParentId(menu.getParentId());
            treeNode.setName(menu.getName());
            
            // 设置路由相关属性
            treeNode.putExtra("name", menu.getName());
            treeNode.putExtra("path", menu.getPath());
            treeNode.putExtra("component", menu.getComponent());
            treeNode.putExtra("redirect", menu.getRedirect());
            treeNode.putExtra("permission", menu.getPermission());

            // 构建meta对象
            Map<String, Object> meta = buildMetaInfo(menu);
            treeNode.putExtra("meta", meta);

        });
    }

    private static Map<String, Object> buildMetaInfo(SysMenu menu) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("title", menu.getName());
        meta.put("api", menu.getApi());
        meta.put("icon", menu.getIcon());
        meta.put("type", menu.getType());
        meta.put("hidden", menu.isHidden());
        meta.put("hiddenBreadcrumb", menu.isHiddenBreadcrumb());
        meta.put("fullPage", menu.isFullPage());
        meta.put("weight", menu.getWeight());
        meta.put("tag", menu.getTag());
        return meta;
    }
}