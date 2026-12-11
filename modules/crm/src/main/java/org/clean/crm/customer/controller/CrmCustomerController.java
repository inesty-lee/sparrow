package org.clean.crm.customer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.crm.customer.dto.CrmCustomerModifyDTO;
import org.clean.crm.customer.dto.CrmCustomerSaveDTO;
import org.clean.crm.customer.entity.CrmCustomer;
import org.clean.crm.customer.query.CrmCustomerQuery;
import org.clean.crm.customer.service.CrmCustomerService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("crm/customer")
@RequiredArgsConstructor
@Tag(name = "CRM客户管理")
public class CrmCustomerController {

    private final CrmCustomerService customerService;

    @GetMapping("page")
    @Operation(summary = "客户-分页查询")
    public R<Page<CrmCustomer>> page(Page<CrmCustomer> page, CrmCustomerQuery query) {
        return R.ok(customerService.pageCustomer(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "客户-列表查询")
    public R<List<CrmCustomer>> list(CrmCustomerQuery query) {
        return R.ok(customerService.listCustomer(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "客户-详情")
    public R<CrmCustomer> detail(@PathVariable Serializable id) {
        return R.ok(customerService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("crm:customer:add")
    @Operation(summary = "客户-新增")
    @OperateType.Log(title = "客户-新增", operateType = OperateType.INSERT, module = "crm", targetType = "customer")
    public R<?> save(@RequestBody CrmCustomerSaveDTO dto) {
        customerService.saveCustomer(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("crm:customer:update")
    @Operation(summary = "客户-修改")
    @OperateType.Log(title = "客户-修改", operateType = OperateType.UPDATE, module = "crm", targetType = "customer")
    public R<?> update(@RequestBody CrmCustomerModifyDTO dto) {
        customerService.updateCustomer(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("crm:customer:delete")
    @Operation(summary = "客户-删除")
    @OperateType.Log(title = "客户-删除", operateType = OperateType.DELETE, module = "crm", targetType = "customer")
    public R<?> delete(@PathVariable Serializable id) {
        customerService.deleteCustomer(id);
        return R.ok("删除成功");
    }

    @PostMapping("assign/{customerId}")
    @SaCheckPermission("crm:customer:assign")
    @Operation(summary = "客户-分配负责人")
    @OperateType.Log(title = "客户-分配负责人", operateType = OperateType.UPDATE, module = "crm", targetType = "customer")
    public R<?> assignOwner(@PathVariable Long customerId,
                            @RequestParam Long userId,
                            @RequestParam String userName) {
        customerService.assignOwner(customerId, userId, userName);
        return R.ok("分配成功");
    }
}
