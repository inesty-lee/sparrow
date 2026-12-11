package org.clean.wms.supplier.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.supplier.dto.WmsSupplierSaveDTO;
import org.clean.wms.supplier.entity.WmsSupplier;
import org.clean.wms.supplier.query.WmsSupplierQuery;
import org.clean.wms.supplier.service.WmsSupplierService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/supplier")
@RequiredArgsConstructor
@Tag(name = "供应商管理")
public class WmsSupplierController {

    private final WmsSupplierService supplierService;

    @GetMapping("page")
    @Operation(summary = "供应商-分页查询")
    public R<Page<WmsSupplier>> page(Page<WmsSupplier> page, WmsSupplierQuery query) {
        return R.ok(supplierService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "供应商-列表查询")
    public R<List<WmsSupplier>> list(WmsSupplierQuery query) {
        return R.ok(supplierService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "供应商-详情")
    public R<WmsSupplier> detail(@PathVariable Serializable id) {
        return R.ok(supplierService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:supplier:add")
    @Operation(summary = "供应商-新增")
    @OperateType.Log(title = "供应商-新增", operateType = OperateType.INSERT, module = "wms", targetType = "supplier")
    public R<?> save(@RequestBody WmsSupplierSaveDTO dto) {
        supplierService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:supplier:edit")
    @Operation(summary = "供应商-修改")
    @OperateType.Log(title = "供应商-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "supplier")
    public R<?> update(@RequestBody WmsSupplierSaveDTO dto) {
        supplierService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:supplier:delete")
    @Operation(summary = "供应商-删除")
    @OperateType.Log(title = "供应商-删除", operateType = OperateType.DELETE, module = "wms", targetType = "supplier")
    public R<?> delete(@PathVariable Serializable id) {
        supplierService.delete(id);
        return R.ok("删除成功");
    }
}
