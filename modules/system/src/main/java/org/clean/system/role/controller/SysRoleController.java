package org.clean.system.role.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.role.dto.GrantDataPermissionDTO;
import org.clean.system.role.dto.GrantPermissionDTO;
import org.clean.system.role.dto.RoleCopyDTO;
import org.clean.system.role.dto.RoleMenuScopeDTO;
import org.clean.system.role.entity.SysRole;
import org.clean.system.role.service.SysRoleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("role")
@Tag(name = "角色管理")
public class SysRoleController {

    private final SysRoleService roleService;

    @GetMapping("/page")
    @Operation(summary = "角色分页")
    public R<Page<SysRole>> page(Page<SysRole> page, SysRole role) {
        Page<SysRole> res = roleService.pageSysRole(page, role);
        return R.ok(res);
    }

    @GetMapping("/list")
    @Operation(summary = "角色列表")
    public R<List<SysRole>> list() {
        List<SysRole> list = roleService.listRole();
        return R.ok(list);
    }

    @PostMapping("/add")
    @SaCheckPermission("system:role:add")
    @Operation(summary = "添加角色")
    @OperateType.Log(title = "添加角色", operateType = OperateType.INSERT, module = "system", targetType = "role")
    public R<?> addRole(@RequestBody SysRole role) {
        roleService.addRole(role);
        return R.ok("角色添加成功");
    }

    @PostMapping("/copy")
    @SaCheckPermission("system:role:add")
    @Operation(summary = "复制角色（新角色信息 + 源角色的菜单/数据权限）")
    @OperateType.Log(title = "复制角色（新角色信息 + 源角色的菜单/数据权限）", operateType = OperateType.INSERT, module = "system", targetType = "role")
    public R<Long> copyRole(@RequestBody RoleCopyDTO dto) {
        // 返回新角色ID
        return R.ok(roleService.copyRole(dto));
    }

    @PostMapping("/update")
    @SaCheckPermission("system:role:edit")
    @Operation(summary = "更新角色")
    @OperateType.Log(title = "更新角色", operateType = OperateType.UPDATE, module = "system", targetType = "role")
    public R<?> updateRole(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return R.ok("角色更新成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("system:role:delete")
    @Operation(summary = "删除角色")
    @OperateType.Log(title = "删除角色", operateType = OperateType.DELETE, module = "system", targetType = "role")
    public R<?> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return R.ok("角色删除成功");
    }

    @PostMapping("/grant-permission")
    @SaCheckPermission("system:role:grantMenu")
    @Operation(summary = "角色授权")
    @OperateType.Log(title = "角色授权", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> grantPermToRole(@RequestBody GrantPermissionDTO dto) {
        roleService.grantPermissionToRole(dto);
        return R.ok("权限分配成功");
    }

    // ==================== 数据权限接口 ====================


    @PostMapping("/data-perm/menu")
    @SaCheckPermission("system:role:grantMenu")
    @Operation(summary = "授予角色菜单权限")
    @OperateType.Log(title = "授予角色菜单权限", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> grantRoleMenu(@RequestBody GrantDataPermissionDTO dto) {
        roleService.grantRoleMenu(dto);
        return R.ok("菜单权限分配成功");
    }

    @GetMapping("/data-perm/menu/{roleId}")
    @Operation(summary = "查询角色的菜单权限")
    public R<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        return R.ok(roleService.getRoleMenuIds(roleId));
    }

    @GetMapping("/data-perm/menu-scope/{roleId}")
    @Operation(summary = "查询角色在各页面菜单上的数据范围")
    public R<List<Map<String, Object>>> getRoleMenuScopes(@PathVariable Long roleId) {
        return R.ok(roleService.getRoleMenuScopes(roleId));
    }

    @PostMapping("/data-perm/menu-scope")
    @SaCheckPermission("system:role:grantMenu")
    @Operation(summary = "保存角色在各页面菜单上的数据范围")
    @OperateType.Log(title = "保存角色在各页面菜单上的数据范围", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> saveRoleMenuScopes(@RequestBody RoleMenuScopeDTO dto) {
        roleService.saveRoleMenuScopes(dto);
        return R.ok("菜单数据范围保存成功");
    }

    @GetMapping("/data-perm/area/{roleId}")
    @Operation(summary = "查询角色的区域权限")
    public R<List<Long>> getRoleAreaIds(@PathVariable Long roleId) {
        return R.ok(roleService.getRoleAreaIds(roleId));
    }

    @PostMapping("/data-perm/area")
    @SaCheckPermission("system:role:grantData")
    @Operation(summary = "授予角色区域权限")
    @OperateType.Log(title = "授予角色区域权限", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> grantRoleArea(@RequestBody GrantDataPermissionDTO dto) {
        roleService.grantRoleArea(dto);
        return R.ok("区域权限分配成功");
    }

    @GetMapping("/data-perm/dept/{roleId}")
    @Operation(summary = "查询角色的部门权限")
    public R<List<Long>> getRoleDeptIds(@PathVariable Long roleId) {
        return R.ok(roleService.getRoleDeptIds(roleId));
    }

    @PostMapping("/data-perm/dept")
    @SaCheckPermission("system:role:grantData")
    @Operation(summary = "授予角色部门权限和数据范围")
    @OperateType.Log(title = "授予角色部门权限和数据范围", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> grantRoleDept(@RequestBody GrantDataPermissionDTO dto) {
        roleService.grantRoleDept(dto);
        return R.ok("部门权限分配成功");
    }

    @GetMapping("/data-scope/{roleId}")
    @Operation(summary = "查询角色的数据范围")
    public R<Integer> getDataScope(@PathVariable Long roleId) {
        return R.ok(roleService.getDataScope(roleId));
    }

    @GetMapping("/data-perm/post/{roleId}")
    @Operation(summary = "查询角色的岗位权限")
    public R<List<Long>> getRolePostIds(@PathVariable Long roleId) {
        return R.ok(roleService.getRolePostIds(roleId));
    }

    @PostMapping("/data-perm/post")
    @SaCheckPermission("system:role:grantData")
    @Operation(summary = "授予角色岗位权限")
    @OperateType.Log(title = "授予角色岗位权限", operateType = OperateType.GRANT, module = "system", targetType = "role")
    public R<?> grantRolePost(@RequestBody GrantDataPermissionDTO dto) {
        roleService.grantRolePost(dto);
        return R.ok("岗位权限分配成功");
    }
}
