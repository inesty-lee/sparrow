package org.clean.crm.customer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.crm.customer.dto.CrmContactSaveDTO;
import org.clean.crm.customer.service.CrmContactService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("crm/contact")
@RequiredArgsConstructor
@Tag(name = "CRM联系人管理")
public class CrmContactController {

    private final CrmContactService contactService;

    @GetMapping("list/{customerId}")
    @Operation(summary = "联系人-列表")
    public R<List<?>> list(@PathVariable Long customerId) {
        return R.ok(contactService.listByCustomerId(customerId));
    }

    @PostMapping("save")
    @SaCheckPermission("crm:contact:save")
    @Operation(summary = "联系人-新增")
    @OperateType.Log(title = "联系人-新增", operateType = OperateType.INSERT, module = "crm", targetType = "contact")
    public R<?> save(@RequestBody CrmContactSaveDTO dto) {
        contactService.saveContact(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("crm:contact:save")
    @Operation(summary = "联系人-修改")
    @OperateType.Log(title = "联系人-修改", operateType = OperateType.UPDATE, module = "crm", targetType = "contact")
    public R<?> update(@RequestBody CrmContactSaveDTO dto) {
        contactService.updateContact(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("crm:contact:delete")
    @Operation(summary = "联系人-删除")
    @OperateType.Log(title = "联系人-删除", operateType = OperateType.DELETE, module = "crm", targetType = "contact")
    public R<?> delete(@PathVariable Serializable id) {
        contactService.deleteContact(id);
        return R.ok("删除成功");
    }
}
