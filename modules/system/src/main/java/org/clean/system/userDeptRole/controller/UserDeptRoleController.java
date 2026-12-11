package org.clean.system.userDeptRole.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.userDeptRole.dto.UserDeptRoleDTO;
import org.clean.system.userDeptRole.service.SysUserDeptRoleService;
import org.clean.system.userDeptRole.vo.UserDeptRoleVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户部门角色配置控制器：仅做参数接收与响应包装，业务逻辑下沉到 SysUserDeptRoleService
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("user-dept-role")
@Tag(name = "用户部门角色配置")
public class UserDeptRoleController {

    private final SysUserDeptRoleService userDeptRoleService;

    @GetMapping("/users-by-dept/{deptId}")
    @Operation(summary = "获取部门下的用户列表及其角色配置")
    public R<List<UserDeptRoleVO>> getUsersByDept(@PathVariable Long deptId) {
        return R.ok(userDeptRoleService.listUsersByDept(deptId));
    }

    @GetMapping("/user-roles/{userId}/{deptId}")
    @Operation(summary = "获取用户在指定部门下的角色ID列表")
    public R<List<Long>> getUserRoleIds(@PathVariable Long userId, @PathVariable Long deptId) {
        List<Long> roleIds = userDeptRoleService.getRoleIdsByUserAndDept(userId, deptId);
        return R.ok(roleIds);
    }

    @PostMapping("/save")
    @SaCheckPermission("system:userDeptRole:save")
    @Operation(summary = "保存用户部门角色配置")
    @OperateType.Log(title = "保存用户部门角色配置", operateType = OperateType.INSERT, module = "system", targetType = "userDeptRole")
    public R<?> saveUserDeptRole(@RequestBody UserDeptRoleDTO dto) {
        userDeptRoleService.saveUserDeptRole(dto);
        return R.ok("配置成功");
    }

    @PostMapping("/batch-save")
    @SaCheckPermission("system:userDeptRole:batchSave")
    @Operation(summary = "批量保存用户部门角色配置")
    @OperateType.Log(title = "批量保存用户部门角色配置", operateType = OperateType.INSERT, module = "system", targetType = "userDeptRole")
    public R<?> batchSaveUserDeptRole(@RequestBody List<UserDeptRoleDTO> dtoList) {
        userDeptRoleService.batchSaveUserDeptRoles(dtoList);
        return R.ok("批量配置成功");
    }

    @DeleteMapping("/user/{userId}/dept/{deptId}")
    @SaCheckPermission("system:userDeptRole:delete")
    @Operation(summary = "删除用户在指定部门下的所有角色配置")
    @OperateType.Log(title = "删除用户在指定部门下的所有角色配置", operateType = OperateType.DELETE, module = "system", targetType = "userDeptRole")
    public R<?> removeUserDeptRole(@PathVariable Long userId, @PathVariable Long deptId) {
        userDeptRoleService.removeByUserAndDept(userId, deptId);
        return R.ok("删除成功");
    }

    @PostMapping("/batch-get")
    @Operation(summary = "批量获取用户在部门下的角色配置")
    @OperateType.Log(title = "批量获取用户在部门下的角色配置", operateType = OperateType.INSERT, module = "system", targetType = "userDeptRole")
    public R<List<UserDeptRoleVO>> batchGetUserDeptRoles(@RequestBody List<Long> userIds, @RequestParam Long deptId) {
        return R.ok(userDeptRoleService.listUserRoleConfigs(userIds, deptId));
    }
}
