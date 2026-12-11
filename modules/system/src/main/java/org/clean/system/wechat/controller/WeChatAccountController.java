package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatAccountSaveDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.service.WeChatAccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/account")
@RequiredArgsConstructor
public class WeChatAccountController {

    private final WeChatAccountService accountService;

    @GetMapping("page")
    @SaCheckPermission("system:wechat:account:list")
    public R<Page<SysWechatAccount>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          String accountName, Integer status) {
        Page<SysWechatAccount> page = accountService.page(pageNumber, pageSize, accountName, status);
        page.getRecords().forEach(account -> account.setAppSecret(null));
        return R.ok(page);
    }

    @GetMapping("list")
    @SaCheckPermission("system:wechat:account:list")
    public R<List<SysWechatAccount>> list() {
        List<SysWechatAccount> list = accountService.listEnabled();
        list.forEach(account -> account.setAppSecret(null));
        return R.ok(list);
    }

    @GetMapping("detail/{id}")
    @SaCheckPermission("system:wechat:account:list")
    public R<SysWechatAccount> detail(@PathVariable Long id) {
        SysWechatAccount account = accountService.getById(id);
        account.setAppSecret(null);
        return R.ok(account);
    }

    @PostMapping("save")
    @SaCheckPermission("system:wechat:account:add")
    @OperateType.Log(title = "保存微信公众号", operateType = OperateType.INSERT, module = "system", targetType = "wechatAccount")
    public R<SysWechatAccount> save(@RequestBody WeChatAccountSaveDTO dto) {
        SysWechatAccount account = accountService.save(dto);
        account.setAppSecret(null);
        return R.ok(account);
    }

    @PutMapping("update")
    @SaCheckPermission("system:wechat:account:edit")
    @OperateType.Log(title = "更新微信公众号", operateType = OperateType.UPDATE, module = "system", targetType = "wechatAccount")
    public R<SysWechatAccount> update(@RequestBody WeChatAccountSaveDTO dto) {
        SysWechatAccount account = accountService.update(dto);
        account.setAppSecret(null);
        return R.ok(account);
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:wechat:account:delete")
    @OperateType.Log(title = "删除微信公众号", operateType = OperateType.DELETE, module = "system", targetType = "wechatAccount")
    public R<?> delete(@PathVariable Long id) {
        accountService.delete(id);
        return R.ok();
    }
}
