package org.clean.wms.warehouse.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.warehouse.dto.WmsWarehouseSaveDTO;
import org.clean.wms.warehouse.entity.WmsWarehouse;
import org.clean.wms.warehouse.query.WmsWarehouseQuery;
import org.clean.wms.warehouse.service.WmsWarehouseService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/warehouse")
@RequiredArgsConstructor
@Tag(name = "仓库管理")
public class WmsWarehouseController {

    private final WmsWarehouseService warehouseService;

    @GetMapping("page")
    @Operation(summary = "仓库-分页查询")
    public R<Page<WmsWarehouse>> page(Page<WmsWarehouse> page, WmsWarehouseQuery query) {
        return R.ok(warehouseService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "仓库-列表查询")
    public R<List<WmsWarehouse>> list(WmsWarehouseQuery query) {
        return R.ok(warehouseService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "仓库-详情")
    public R<WmsWarehouse> detail(@PathVariable Serializable id) {
        return R.ok(warehouseService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:warehouse:add")
    @Operation(summary = "仓库-新增")
    @OperateType.Log(title = "仓库-新增", operateType = OperateType.INSERT, module = "wms", targetType = "warehouse")
    public R<?> save(@RequestBody WmsWarehouseSaveDTO dto) {
        warehouseService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:warehouse:edit")
    @Operation(summary = "仓库-修改")
    @OperateType.Log(title = "仓库-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "warehouse")
    public R<?> update(@RequestBody WmsWarehouseSaveDTO dto) {
        warehouseService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:warehouse:delete")
    @Operation(summary = "仓库-删除")
    @OperateType.Log(title = "仓库-删除", operateType = OperateType.DELETE, module = "wms", targetType = "warehouse")
    public R<?> delete(@PathVariable Serializable id) {
        warehouseService.delete(id);
        return R.ok("删除成功");
    }
}
