package org.clean.system.role.service;

import cn.hutool.core.collection.CollectionUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.menu.mapper.SysMenuMapper;
import org.clean.system.role.dto.GrantDataPermissionDTO;
import org.clean.system.role.dto.GrantPermissionDTO;
import org.clean.system.role.dto.RoleCopyDTO;
import org.clean.system.role.dto.RoleMenuScopeDTO;
import org.clean.system.role.entity.SysRole;
import org.clean.system.role.entity.SysRoleArea;
import org.clean.system.role.entity.SysRoleDept;
import org.clean.system.role.entity.SysRolePost;
import org.clean.system.role.enums.DataScopeEnum;
import org.clean.system.role.mapper.SysRoleAreaMapper;
import org.clean.system.role.mapper.SysRoleDeptMapper;
import org.clean.system.role.mapper.SysRolePostMapper;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.clean.system.roleMenu.mapper.SysRoleMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysRoleAreaMapper sysRoleAreaMapper;
    private final SysRoleDeptMapper sysRoleDeptMapper;
    private final SysRolePostMapper sysRolePostMapper;
    private final SysMenuMapper sysMenuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRole role) {
        checkRoleCode(role);
        role.setCreateTime(LocalDateTime.now()).save();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        checkRoleCode(role);
        role.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(long roleId) {
        SysRole.create().setId(roleId).removeById();
    }

    @Override
    public List<SysRole> listRole() {
        return SysRole.create().list();
    }

    @Override
    public Page<SysRole> pageSysRole(Page<SysRole> page, SysRole role) {
        return SysRole.create()
                .where(SysRole::getRoleName).like(role.getRoleName())
                .orderBy(SysRole::getCreateTime, false)
                .page(page);
    }

    @Override
    public void grantPermissionToRole(GrantPermissionDTO dto) {
        Long roleId = dto.getRoleId();
        ArrayList<Long> permList = dto.getPermList();
        deleteOldPermList(roleId);
        grantNewPermList(roleId, permList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyRole(RoleCopyDTO dto) {
        if (dto.getSourceRoleId() == null) {
            throw ExceptionUtil.bizException("请指定被复制的源角色");
        }
        // 源角色：用于继承数据范围与部门权限
        SysRole source = SysRole.create().where(SysRole::getId).eq(dto.getSourceRoleId()).one();
        if (source == null) {
            throw ExceptionUtil.bizException("源角色不存在，可能已被删除");
        }
        // 创建新角色，并复用角色编码唯一性校验
        SysRole role = SysRole.create()
                .setRoleName(dto.getRoleName())
                .setRoleCode(dto.getRoleCode())
                .setRoleDesc(dto.getRoleDesc())
                .setDataScope(source.getDataScope())
                .setCreateTime(LocalDateTime.now());
        checkRoleCode(role);
        role.save();
        Long newRoleId = role.getId();
        if (newRoleId == null) {
            // 个别主键策略下实体不自增回填，按编码兜底查询
            SysRole saved = SysRole.create().where(SysRole::getRoleCode).eq(role.getRoleCode()).one();
            newRoleId = saved != null ? saved.getId() : null;
        }
        if (newRoleId == null) {
            throw ExceptionUtil.bizException("新角色创建失败，请重试");
        }
        // 复制部门数据权限（数据范围在建角色时已继承）
        List<SysRoleDept> srcDepts = SysRoleDept.create()
                .where(SysRoleDept::getRoleId).eq(source.getId()).list();
        for (SysRoleDept item : srcDepts) {
            sysRoleDeptMapper.insert(SysRoleDept.create().setRoleId(newRoleId).setDeptId(item.getDeptId()));
        }
        // 写入菜单权限（前端在源角色基础上调整后的最终勾选结果）
        List<Long> menuIds = dto.getMenuIds() != null ? dto.getMenuIds() : Collections.emptyList();
        deleteOldPermList(newRoleId);
        grantNewPermList(newRoleId, new ArrayList<>(menuIds));
        // 复制仍在授权菜单范围内的“角色-菜单数据范围”
        copyRoleMenuScopes(source.getId(), newRoleId, menuIds);
        return newRoleId;
    }

    /**
     * 复制源角色在指定菜单上的数据范围（sys_role_menu.data_scope）
     */
    private void copyRoleMenuScopes(Long sourceRoleId, Long newRoleId, List<Long> menuIds) {
        if (menuIds.isEmpty()) {
            return;
        }
        List<SysRoleMenu> sourceScopes = SysRoleMenu.create()
                .where(SysRoleMenu::getRoleId).eq(sourceRoleId)
                .and(SysRoleMenu::getDataScope).isNotNull()
                .list();
        if (sourceScopes.isEmpty()) {
            return;
        }
        Set<Long> menuIdSet = new HashSet<>(menuIds);
        List<SysRoleMenu> copyList = new ArrayList<>();
        for (SysRoleMenu sourceScope : sourceScopes) {
            if (menuIdSet.contains(sourceScope.getMenuId())) {
                copyList.add(SysRoleMenu.create()
                        .setRoleId(newRoleId)
                        .setMenuId(sourceScope.getMenuId())
                        .setDataScope(sourceScope.getDataScope()));
            }
        }
        if (!copyList.isEmpty()) {
            sysRoleMenuMapper.insertBatch(copyList);
        }
    }

    @Override
    public List<Map<String, Object>> getRoleMenuScopes(Long roleId) {
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectListByQuery(
                QueryWrapper.create().where(SysRoleMenu::getRoleId).eq(roleId));
        if (roleMenus.isEmpty()) {
            return Collections.emptyList();
        }
        List<SysMenu> allMenus = sysMenuMapper.selectListByQuery(QueryWrapper.create());
        Map<Long, SysMenu> menuMap = allMenus.stream()
                .collect(Collectors.toMap(SysMenu::getId, m -> m, (a, b) -> a));
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRoleMenu roleMenu : roleMenus) {
            SysMenu menu = menuMap.get(roleMenu.getMenuId());
            // 只在页面行(type='menu')上提供范围配置，按钮行沿用全局
            if (menu == null || !"menu".equals(menu.getType())) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("menuId", menu.getId());
            item.put("name", buildMenuPath(menuMap, menu));
            item.put("dataScope", roleMenu.getDataScope() == null ? null : roleMenu.getDataScope().getCode());
            result.add(item);
        }
        return result;
    }

    /**
     * 拼接菜单完整路径（如 系统管理/角色管理）
     */
    private String buildMenuPath(Map<Long, SysMenu> menuMap, SysMenu menu) {
        LinkedList<String> names = new LinkedList<>();
        SysMenu current = menu;
        while (current != null) {
            names.addFirst(current.getName());
            if (current.getParentId() == null || current.getParentId() == 0L) {
                break;
            }
            current = menuMap.get(current.getParentId());
        }
        return String.join("/", names);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoleMenuScopes(RoleMenuScopeDTO dto) {
        if (dto.getRoleId() == null) {
            throw ExceptionUtil.bizException("角色ID不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            return;
        }
        for (RoleMenuScopeDTO.MenuScopeItem item : dto.getItems()) {
            if (item.getMenuId() == null) {
                continue;
            }
            QueryWrapper existed = QueryWrapper.create()
                    .where(SysRoleMenu::getRoleId).eq(dto.getRoleId())
                    .and(SysRoleMenu::getMenuId).eq(item.getMenuId());
            // 仅处理已授权该菜单的角色-菜单关联；sys_role_menu 为复合主键(role_id,menu_id)，
            // 无单列主键不能 updateById，采用“删旧插新”方式写回（dataScope 可为 null 表示沿用全局）
            if (sysRoleMenuMapper.selectCountByQuery(existed) == 0) {
                continue;
            }
            sysRoleMenuMapper.deleteByQuery(existed);
            sysRoleMenuMapper.insert(SysRoleMenu.create()
                    .setRoleId(dto.getRoleId())
                    .setMenuId(item.getMenuId())
                    .setDataScope(DataScopeEnum.fromCode(item.getDataScope())));
        }
    }

    private void checkRoleCode(SysRole role) {
        role.where(SysRole::getRoleCode).eq(role.getRoleCode());
        Long roleId = role.getId();
        if (Objects.nonNull(roleId)) {
            role.where(SysRole::getId).ne(roleId);
        }
        SysRole temp = role.one();
        if (Objects.nonNull(temp)) {
            throw ExceptionUtil.bizException("角色编码已存在，请重新输入");
        }
    }

    private void deleteOldPermList(Long roleId) {
        SysRoleMenu.create().where(SysRoleMenu::getRoleId).eq(roleId).remove();
    }

    private void grantNewPermList(Long roleId, ArrayList<Long> permList) {
        if (CollectionUtil.isEmpty(permList)) {
            return;
        }
        ArrayList<SysRoleMenu> sysRoleMenus = new ArrayList<>();
        permList.forEach(item -> sysRoleMenus.add(SysRoleMenu.create().setRoleId(roleId).setMenuId(item)));
        sysRoleMenuMapper.insertBatch(sysRoleMenus);
    }

    // ==================== 数据权限 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantRoleMenu(GrantDataPermissionDTO dto) {
        Long roleId = dto.getRoleId();
        // 先删除旧关联，再添加新关联
        SysRoleMenu.create().where(SysRoleMenu::getRoleId).eq(roleId).remove();
        if (CollectionUtil.isEmpty(dto.getDataIds())) {
            return;
        }
        List<SysRoleMenu> relations = dto.getDataIds().stream()
                .map(menuId -> SysRoleMenu.create().setRoleId(roleId).setMenuId(menuId))
                .collect(Collectors.toList());
        sysRoleMenuMapper.insertBatch(relations);
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return SysRoleMenu.create().where(SysRoleMenu::getRoleId).eq(roleId).list()
                .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantRoleArea(GrantDataPermissionDTO dto) {
        Long roleId = dto.getRoleId();
        // 先删除旧关联，再添加新关联
        SysRoleArea.create().where(SysRoleArea::getRoleId).eq(roleId).remove();
        if (CollectionUtil.isEmpty(dto.getDataIds())) {
            return;
        }
        List<SysRoleArea> relations = dto.getDataIds().stream()
                .map(areaId -> SysRoleArea.create().setRoleId(roleId).setAreaId(areaId))
                .collect(Collectors.toList());
        sysRoleAreaMapper.insertBatch(relations);
    }

    @Override
    public List<Long> getRoleAreaIds(Long roleId) {
        return SysRoleArea.create().where(SysRoleArea::getRoleId).eq(roleId).list()
                .stream().map(SysRoleArea::getAreaId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantRoleDept(GrantDataPermissionDTO dto) {
        Long roleId = dto.getRoleId();
        // 保存数据范围到角色表
        if (dto.getDataScope() != null) {
            SysRole role = SysRole.create().where(SysRole::getId).eq(roleId).one();
            if (role != null) {
                role.setDataScope(DataScopeEnum.fromCode(dto.getDataScope()));
                role.updateById();
            }
        }
        // 先删除旧关联，再添加新关联（仅当数据范围为自定义时前端才传部门）
        SysRoleDept.create().where(SysRoleDept::getRoleId).eq(roleId).remove();
        if (CollectionUtil.isEmpty(dto.getDataIds())) {
            return;
        }
        List<SysRoleDept> relations = dto.getDataIds().stream()
                .map(deptId -> SysRoleDept.create().setRoleId(roleId).setDeptId(deptId))
                .collect(Collectors.toList());
        sysRoleDeptMapper.insertBatch(relations);
    }

    @Override
    public List<Long> getRoleDeptIds(Long roleId) {
        return SysRoleDept.create().where(SysRoleDept::getRoleId).eq(roleId).list()
                .stream().map(SysRoleDept::getDeptId).collect(Collectors.toList());
    }

    @Override
    public Integer getDataScope(Long roleId) {
        SysRole role = SysRole.create().where(SysRole::getId).eq(roleId).one();
        if (role == null || role.getDataScope() == null) {
            return DataScopeEnum.CUSTOM.getCode();
        }
        return role.getDataScope().getCode();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantRolePost(GrantDataPermissionDTO dto) {
        Long roleId = dto.getRoleId();
        // 先删除旧关联，再添加新关联
        SysRolePost.create().where(SysRolePost::getRoleId).eq(roleId).remove();
        if (CollectionUtil.isEmpty(dto.getDataIds())) {
            return;
        }
        List<SysRolePost> relations = dto.getDataIds().stream()
                .map(postId -> SysRolePost.create().setRoleId(roleId).setPostId(postId))
                .collect(Collectors.toList());
        sysRolePostMapper.insertBatch(relations);
    }

    @Override
    public List<Long> getRolePostIds(Long roleId) {
        return SysRolePost.create().where(SysRolePost::getRoleId).eq(roleId).list()
                .stream().map(SysRolePost::getPostId).collect(Collectors.toList());
    }

}
