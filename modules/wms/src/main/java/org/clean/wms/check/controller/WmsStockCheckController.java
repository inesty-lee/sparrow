package org.clean.wms.check.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.check.dto.WmsStockCheckSaveDTO;
import org.clean.wms.check.entity.WmsStockCheck;
import org.clean.wms.check.entity.WmsStockCheckDetail;
import org.clean.wms.check.query.WmsStockCheckQuery;
import org.clean.wms.check.service.WmsStockCheckService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "库存盘点管理")
@RestController
@RequestMapping("/wms/check")
@RequiredArgsConstructor
public class WmsStockCheckController {

    private final WmsStockCheckService checkService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<Page<WmsStockCheck>> page(Page<WmsStockCheck> page, WmsStockCheckQuery query) {
        return R.ok(checkService.page(page, query));
    }

    @Operation(summary = "列表查询")
    @GetMapping("/list")
    public R<List<WmsStockCheck>> list(WmsStockCheckQuery query) {
        return R.ok(checkService.list(query));
    }

    @Operation(summary = "详情查询")
    @GetMapping("/detail/{id}")
    public R<WmsStockCheck> getById(@PathVariable Long id) {
        return R.ok(checkService.getById(id));
    }

    @Operation(summary = "查询盘点明细")
    @GetMapping("/detail/{checkId}")
    public R<List<WmsStockCheckDetail>> getDetails(@PathVariable Long checkId) {
        return R.ok(checkService.getDetails(checkId));
    }

    @Operation(summary = "新增")
    @PostMapping
    @SaCheckPermission("wms:check:add")
    @OperateType.Log(title = "新增", operateType = OperateType.INSERT, module = "wms", targetType = "check")
    public R<Void> save(@RequestBody WmsStockCheckSaveDTO dto) {
        checkService.save(dto);
        return R.ok();
    }

    @Operation(summary = "修改")
    @PutMapping
    @SaCheckPermission("wms:check:edit")
    @OperateType.Log(title = "修改", operateType = OperateType.UPDATE, module = "wms", targetType = "check")
    public R<Void> update(@RequestBody WmsStockCheckSaveDTO dto) {
        checkService.update(dto);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    @SaCheckPermission("wms:check:delete")
    @OperateType.Log(title = "删除", operateType = OperateType.DELETE, module = "wms", targetType = "check")
    public R<Void> delete(@PathVariable Long id) {
        checkService.delete(id);
        return R.ok();
    }

    @Operation(summary = "审核")
    @PostMapping("/approve/{id}")
    @SaCheckPermission("wms:check:approve")
    @OperateType.Log(title = "审核", operateType = OperateType.UPDATE, module = "wms", targetType = "check")
    public R<Void> approve(@PathVariable Long id) {
        checkService.approve(id);
        return R.ok();
    }

    @Operation(summary = "完成盘点")
    @PostMapping("/complete/{id}")
    @SaCheckPermission("wms:check:complete")
    @OperateType.Log(title = "完成盘点", operateType = OperateType.UPDATE, module = "wms", targetType = "check")
    public R<Void> complete(@PathVariable Long id) {
        checkService.complete(id);
        return R.ok();
    }

    @Operation(summary = "取消")
    @PostMapping("/cancel/{id}")
    @SaCheckPermission("wms:check:edit")
    @OperateType.Log(title = "取消", operateType = OperateType.UPDATE, module = "wms", targetType = "check")
    public R<Void> cancel(@PathVariable Long id) {
        checkService.cancel(id);
        return R.ok();
    }
}
