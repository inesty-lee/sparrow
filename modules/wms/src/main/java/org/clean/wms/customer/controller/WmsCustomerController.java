package org.clean.wms.customer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.customer.dto.WmsCustomerSaveDTO;
import org.clean.wms.customer.entity.WmsCustomer;
import org.clean.wms.customer.query.WmsCustomerQuery;
import org.clean.wms.customer.service.WmsCustomerService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/customer")
@RequiredArgsConstructor
@Tag(name = "客户管理")
public class WmsCustomerController {

    private final WmsCustomerService customerService;

    @GetMapping("page")
    @Operation(summary = "客户-分页查询")
    public R<Page<WmsCustomer>> page(Page<WmsCustomer> page, WmsCustomerQuery query) {
        return R.ok(customerService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "客户-列表查询")
    public R<List<WmsCustomer>> list(WmsCustomerQuery query) {
        return R.ok(customerService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "客户-详情")
    public R<WmsCustomer> detail(@PathVariable Serializable id) {
        return R.ok(customerService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:customer:add")
    @Operation(summary = "客户-新增")
    @OperateType.Log(title = "客户-新增", operateType = OperateType.INSERT, module = "wms", targetType = "customer")
    public R<?> save(@RequestBody WmsCustomerSaveDTO dto) {
        customerService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:customer:edit")
    @Operation(summary = "客户-修改")
    @OperateType.Log(title = "客户-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "customer")
    public R<?> update(@RequestBody WmsCustomerSaveDTO dto) {
        customerService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:customer:delete")
    @Operation(summary = "客户-删除")
    @OperateType.Log(title = "客户-删除", operateType = OperateType.DELETE, module = "wms", targetType = "customer")
    public R<?> delete(@PathVariable Serializable id) {
        customerService.delete(id);
        return R.ok("删除成功");
    }
}
