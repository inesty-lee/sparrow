package org.clean.system.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.user.dto.InviteUserDTO;
import org.clean.system.user.dto.UserImportRow;
import org.clean.system.user.dto.UserModifyDTO;
import org.clean.system.user.dto.UserSaveDTO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.query.UserPageQuery;
import org.clean.system.user.service.SysUserService;
import org.clean.system.user.service.UserExportService;
import org.clean.system.user.service.UserImportService;
import org.clean.system.user.vo.UserVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("user")
@RequiredArgsConstructor
@Tag(name = "账号管理")
public class SysUserController {

    private final SysUserService userService;
    private final UserExportService userExportService;
    private final UserImportService userImportService;

    @Operation(summary = "下载用户导入模板")
    @GetMapping("import-template")
    @SaCheckPermission("system:user:import")
    public void importTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("用户导入模板", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), UserImportRow.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("用户导入")
                .doWrite(Collections.emptyList());
    }

    @Operation(summary = "批量导入用户")
    @PostMapping("import")
    @SaCheckPermission("system:user:import")
    @OperateType.Log(title = "批量导入用户", operateType = OperateType.IMPORT, module = "system", targetType = "user")
    public R<Map<String, Object>> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        return R.ok(userImportService.importUsers(file));
    }

    @GetMapping("page")
    @SaCheckPermission("system:user:view")
    @Operation(summary = "用户-分页查询")
    @OperateType.Log(title = "用户-分页查询")
    public R<Page<UserVO>> page(Page<SysUser> userPage, UserPageQuery userPageQuery) {
        Page<UserVO> page = userService.pageUser(userPage, userPageQuery);
        return R.ok(page);
    }

    @GetMapping("detail/{id}")
    @SaCheckPermission("system:user:view")
    @Operation(summary = "获取用户详情")
    public R<UserVO> detail(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return R.ok(userVO);
    }

    @PostMapping("save")
    @SaCheckPermission("system:user:add")
    @Operation(summary = "添加用户")
    @OperateType.Log(title = "添加用户", operateType = OperateType.INSERT, module = "system", targetType = "user")
    public R<?> saveUser(@Valid @RequestBody UserSaveDTO userSaveDTO) {
        userService.saveUser(userSaveDTO);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("system:user:update")
    @Operation(summary = "更新用户")
    @OperateType.Log(title = "更新用户", operateType = OperateType.UPDATE, module = "system", targetType = "user")
    public R<?> update(@Valid @RequestBody UserModifyDTO userModifyDTO) {
        userService.updateUser(userModifyDTO);
        return R.ok("更新成功");
    }

    @PostMapping("invite")
    @SaCheckPermission("system:user:add")
    @Operation(summary = "邀请已有账号加入当前商家")
    @OperateType.Log(title = "邀请账号加入商家", operateType = OperateType.INSERT, module = "system", targetType = "user")
    public R<?> invite(@Valid @RequestBody InviteUserDTO inviteUserDTO) {
        userService.inviteUser(inviteUserDTO);
        return R.ok("邀请成功");
    }

    @PostMapping("unlock/{id}")
    @SaCheckPermission("system:user:update")
    @Operation(summary = "解除账号登录锁定")
    @OperateType.Log(title = "解除账号登录锁定", operateType = OperateType.UPDATE, module = "system", targetType = "user")
    public R<?> unlock(@PathVariable Long id) {
        userService.unlockUser(id);
        return R.ok("账号已解锁");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("system:user:delete")
    @Operation(summary = "删除用户")
    @OperateType.Log(title = "删除用户", operateType = OperateType.DELETE, module = "system", targetType = "user")
    public R<?> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok("删除成功");
    }

    @PostMapping("password/reset")
    @SaCheckPermission("system:user:resetPwd")
    @Operation(summary = "重置密码")
    @OperateType.Log(title = "重置密码", operateType = OperateType.UPDATE, module = "system", targetType = "user")
    public R<?> resetPassword(
            @Parameter(description = "用户ID") @RequestParam Long id,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return R.ok("密码重置成功");
    }

    @PostMapping("password/update")
    @SaCheckPermission("system:user:password:update")
    @Operation(summary = "修改密码")
    @OperateType.Log(title = "修改密码", operateType = OperateType.UPDATE, module = "system", targetType = "user")
    public R<?> updatePassword(
            @Parameter(description = "用户ID") @RequestParam Long id,
            @Parameter(description = "原密码") @RequestParam String oldPassword,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        userService.updatePassword(id, oldPassword, newPassword);
        return R.ok("密码修改成功");
    }

    @PostMapping("state/update")
    @SaCheckPermission("system:user:state")
    @Operation(summary = "启用/禁用用户")
    @OperateType.Log(title = "启用/禁用用户", operateType = OperateType.UPDATE, module = "system", targetType = "user")
    public R<?> changeState(
            @Parameter(description = "用户ID") @RequestParam Long id,
            @Parameter(description = "状态: 0-禁用, 1-启用") @RequestParam Integer state) {
        userService.updateState(id, state);
        return R.ok(state == 1 ? "用户已启用" : "用户已禁用");
    }

    @GetMapping("username/check")
    @SaCheckPermission("system:user:username:check")
    @Operation(summary = "检查用户名是否存在")
    public R<Boolean> checkUsername(
            @Parameter(description = "用户名") @RequestParam String username,
            @Parameter(description = "排除的用户ID") @RequestParam(required = false) Long excludeId) {
        boolean exists = userService.checkUsernameExists(username, excludeId);
        return R.ok(exists);
    }

    @GetMapping("phone/check")
    @SaCheckPermission("system:user:phone:check")
    @Operation(summary = "检查手机号是否存在")
    public R<Boolean> checkPhone(
            @Parameter(description = "手机号") @RequestParam String phone,
            @Parameter(description = "排除的用户ID") @RequestParam(required = false) Long excludeId) {
        boolean exists = userService.checkPhoneExists(phone, excludeId);
        return R.ok(exists);
    }

    @GetMapping("email/check")
    @SaCheckPermission("system:user:email:check")
    @Operation(summary = "检查邮箱是否存在")
    public R<Boolean> checkEmail(
            @Parameter(description = "邮箱") @RequestParam String email,
            @Parameter(description = "排除的用户ID") @RequestParam(required = false) Long excludeId) {
        boolean exists = userService.checkEmailExists(email, excludeId);
        return R.ok(exists);
    }

    @PostMapping("export")
    @SaCheckPermission("system:user:export")
    @Operation(summary = "导出用户数据")
    @OperateType.Log(title = "导出用户数据", operateType = OperateType.EXPORT, module = "system", targetType = "user", saveRequestParams = true)
    public R<String> export(@RequestBody(required = false) UserPageQuery query) {
        if (query == null) {
            query = new UserPageQuery();
        }
        userExportService.createExportTask(query, null);
        return R.ok("导出任务已创建，请在任务中心查看");
    }
}
