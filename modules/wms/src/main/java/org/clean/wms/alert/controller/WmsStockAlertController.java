package org.clean.wms.alert.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.alert.dto.WmsStockAlertSaveDTO;
import org.clean.wms.alert.entity.WmsStockAlert;
import org.clean.wms.alert.query.WmsStockAlertQuery;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "库存预警管理")
@RestController
@RequestMapping("/wms/alert")
@RequiredArgsConstructor
public class WmsStockAlertController {

    private final WmsStockAlertService alertService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<Page<WmsStockAlert>> page(Page<WmsStockAlert> page, WmsStockAlertQuery query) {
        return R.ok(alertService.page(page, query));
    }

    @Operation(summary = "列表查询")
    @GetMapping("/list")
    public R<List<WmsStockAlert>> list(WmsStockAlertQuery query) {
        return R.ok(alertService.list(query));
    }

    @Operation(summary = "详情查询")
    @GetMapping("/detail/{id}")
    public R<WmsStockAlert> getById(@PathVariable Long id) {
        return R.ok(alertService.getById(id));
    }

    @Operation(summary = "新增")
    @PostMapping
    @OperateType.Log(title = "新增", operateType = OperateType.INSERT, module = "wms", targetType = "alert")
    public R<Void> save(@RequestBody WmsStockAlertSaveDTO dto) {
        alertService.save(dto);
        return R.ok();
    }

    @Operation(summary = "修改")
    @PutMapping
    @OperateType.Log(title = "修改", operateType = OperateType.UPDATE, module = "wms", targetType = "alert")
    public R<Void> update(@RequestBody WmsStockAlertSaveDTO dto) {
        alertService.update(dto);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    @OperateType.Log(title = "删除", operateType = OperateType.DELETE, module = "wms", targetType = "alert")
    public R<Void> delete(@PathVariable Long id) {
        alertService.delete(id);
        return R.ok();
    }

    @Operation(summary = "处理预警")
    @PostMapping("/handle/{id}")
    @SaCheckPermission("wms:alert:handle")
    @OperateType.Log(title = "处理预警", operateType = OperateType.UPDATE, module = "wms", targetType = "alert")
    public R<Void> handle(@PathVariable Long id) {
        alertService.handle(id);
        return R.ok();
    }

    @Operation(summary = "手动检查库存预警")
    @PostMapping("/check")
    @SaCheckPermission("wms:alert:check")
    @OperateType.Log(title = "手动检查库存预警", operateType = OperateType.UPDATE, module = "wms", targetType = "alert")
    public R<Void> checkStockAlert() {
        alertService.checkStockAlert();
        return R.ok();
    }

    @Operation(summary = "获取未处理预警")
    @GetMapping("/unhandle")
    public R<List<WmsStockAlert>> getUnhandleAlerts() {
        return R.ok(alertService.getUnhandleAlerts());
    }
}
