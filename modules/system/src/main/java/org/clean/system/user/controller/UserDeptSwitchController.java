package org.clean.system.user.controller;

import cn.hutool.core.lang.tree.Tree;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.exception.BusinessException;
import org.clean.common.log.OperateType;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.auth.service.AuthService;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.user.service.UserDeptSwitchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户部门切换控制器
 * 职责：专门处理用户部门相关的查询和切换操作
 */
@RestController
@RequestMapping("user/dept")
@RequiredArgsConstructor
@Tag(name = "用户部门管理")
public class UserDeptSwitchController {

    private final UserDeptSwitchService userDeptSwitchService;
    private final AuthService authService;

    @GetMapping("list")
    @Operation(summary = "获取当前用户所属部门列表")
    public R<List<SysDept>> getCurrentUserDepts() {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }
        // C 端用户不参与部门体系
        if ("C".equals(currentUser.getUserCategory())) {
            return R.ok(List.of());
        }
        List<SysDept> list = userDeptSwitchService.getUserDepts(currentUser.getUserId());
        return R.ok(list);
    }

    @PostMapping("switch")
    @Operation(summary = "切换当前用户部门")
    @OperateType.Log(title = "切换当前用户部门", operateType = OperateType.UPDATE, module = "system", targetType = "userDeptSwitch")
    public R<?> switchCurrentUserDept(@RequestParam Long deptId) {
        if (deptId == null) {
            throw new BusinessException("部门ID不能为空");
        }

        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }
        if ("C".equals(currentUser.getUserCategory())) {
            throw new BusinessException("C端用户不支持部门切换");
        }

        userDeptSwitchService.switchUserDept(currentUser.getUserId(), deptId);
        // 部门切换后刷新权限缓存（不同部门可能有不同角色和权限）
        AuthContextHolder.setPermissions(authService.listPermissions(currentUser.getUserId(), deptId));
        return R.ok("部门切换成功");
    }

    @GetMapping("menu/reload")
    @Operation(summary = "重新加载当前用户菜单（切换部门后调用）")
    public R<List<Tree<Long>>> reloadMenu() {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }

        List<Tree<Long>> menuTree = authService.reloadMenuByDept(
            currentUser.getUserId(),
            currentUser.getDeptId()
        );
        return R.ok(menuTree);
    }
}
