package org.clean.crm.customer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.crm.customer.dto.CrmTagSaveDTO;
import org.clean.crm.customer.service.CrmTagService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("crm/tag")
@RequiredArgsConstructor
@Tag(name = "CRM客户标签管理")
public class CrmTagController {

    private final CrmTagService tagService;

    @GetMapping("list")
    @Operation(summary = "标签-列表")
    public R<List<?>> list() {
        return R.ok(tagService.listAll());
    }

    @PostMapping("save")
    @SaCheckPermission("crm:tag:add")
    @Operation(summary = "标签-新增")
    @OperateType.Log(title = "标签-新增", operateType = OperateType.INSERT, module = "crm", targetType = "tag")
    public R<?> save(@RequestBody CrmTagSaveDTO dto) {
        tagService.saveTag(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("crm:tag:update")
    @Operation(summary = "标签-修改")
    @OperateType.Log(title = "标签-修改", operateType = OperateType.UPDATE, module = "crm", targetType = "tag")
    public R<?> update(@RequestBody CrmTagSaveDTO dto) {
        tagService.updateTag(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("crm:tag:delete")
    @Operation(summary = "标签-删除")
    @OperateType.Log(title = "标签-删除", operateType = OperateType.DELETE, module = "crm", targetType = "tag")
    public R<?> delete(@PathVariable Serializable id) {
        tagService.deleteTag(id);
        return R.ok("删除成功");
    }

    @PostMapping("addCustomerTag")
    @SaCheckPermission("crm:customer:tag")
    @Operation(summary = "客户-添加标签")
    @OperateType.Log(title = "客户-添加标签", operateType = OperateType.INSERT, module = "crm", targetType = "tag")
    public R<?> addCustomerTag(@RequestParam Long customerId, @RequestParam Long tagId) {
        tagService.addCustomerTag(customerId, tagId);
        return R.ok("添加成功");
    }

    @PostMapping("removeCustomerTag")
    @SaCheckPermission("crm:customer:tag")
    @Operation(summary = "客户-移除标签")
    @OperateType.Log(title = "客户-移除标签", operateType = OperateType.DELETE, module = "crm", targetType = "tag")
    public R<?> removeCustomerTag(@RequestParam Long customerId, @RequestParam Long tagId) {
        tagService.removeCustomerTag(customerId, tagId);
        return R.ok("移除成功");
    }

    @GetMapping("listByCustomer/{customerId}")
    @Operation(summary = "客户标签-列表")
    public R<List<?>> listByCustomer(@PathVariable Long customerId) {
        return R.ok(tagService.listTagsByCustomerId(customerId));
    }
}
