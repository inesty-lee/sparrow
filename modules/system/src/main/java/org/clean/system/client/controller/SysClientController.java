package org.clean.system.client.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.client.entity.SysClient;
import org.clean.system.client.service.SysClientService;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/system/client")
@RequiredArgsConstructor
public class SysClientController {

    private final SysClientService clientService;

    @GetMapping("page")
    @SaCheckPermission("system:client:view")
    public R<Page<SysClient>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   String keyword, String realm, Integer status) {
        return R.ok(clientService.page(pageNumber, pageSize, keyword, realm, status));
    }

    @PostMapping("save")
    @SaCheckPermission("system:client:add")
    @OperateType.Log(title = "保存客户端", operateType = OperateType.INSERT, module = "system", targetType = "client")
    public R<SysClient> save(@RequestBody SysClient client) {
        return R.ok(clientService.save(client));
    }

    @PutMapping("update")
    @SaCheckPermission("system:client:edit")
    @OperateType.Log(title = "更新客户端", operateType = OperateType.UPDATE, module = "system", targetType = "client")
    public R<SysClient> update(@RequestBody SysClient client) {
        return R.ok(clientService.update(client));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:client:delete")
    @OperateType.Log(title = "删除客户端", operateType = OperateType.DELETE, module = "system", targetType = "client")
    public R<?> delete(@PathVariable Long id) {
        clientService.delete(id);
        return R.ok();
    }
}
