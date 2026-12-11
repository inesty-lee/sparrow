package org.clean.system.account.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.account.dto.ModifyPasswordDTO;
import org.clean.system.account.service.AccountService;
import org.clean.system.account.vo.AccountVO;
import org.springframework.web.bind.annotation.*;

/**
 * 个人账号控制器：当前登录用户自身的账号信息维护（改密码/头像），
 * 从 user/auth 中拆分出的独立入口
 */
@RestController
@RequestMapping("account")
@RequiredArgsConstructor
@Tag(name = "个人账号")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("info")
    @Operation(summary = "获取当前登录用户账号信息")
    public R<AccountVO> info() {
        return R.ok(accountService.getCurrentUserInfo());
    }

    @PostMapping("modifyPassword")
    @Operation(summary = "修改当前用户密码")
    @OperateType.Log(title = "修改当前用户密码", operateType = OperateType.UPDATE, module = "system", targetType = "account")
    public R<?> modifyPassword(@Valid @RequestBody ModifyPasswordDTO dto) {
        accountService.modifyPassword(dto.getOldPassword(), dto.getNewPassword());
        return R.ok("密码修改成功");
    }

    @GetMapping("updateAvatar")
    @Operation(summary = "更新当前用户头像")
    @Parameter(name = "fileName", description = "头像文件名", required = true)
    public R<?> updateAvatar(@RequestParam String fileName) {
        accountService.updateAvatar(fileName);
        return R.ok("头像更新成功");
    }
}
