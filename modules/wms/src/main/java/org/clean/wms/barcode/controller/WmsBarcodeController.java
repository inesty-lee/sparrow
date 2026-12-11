package org.clean.wms.barcode.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.barcode.entity.WmsBarcode;
import org.clean.wms.barcode.service.WmsBarcodeService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "条码管理")
@RestController
@RequestMapping("/wms/barcode")
@RequiredArgsConstructor
public class WmsBarcodeController {

    private final WmsBarcodeService barcodeService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<Page<WmsBarcode>> page(Page<WmsBarcode> page) {
        return R.ok(barcodeService.page(page));
    }

    @Operation(summary = "列表查询")
    @GetMapping("/list")
    public R<List<WmsBarcode>> list() {
        return R.ok(barcodeService.list());
    }

    @Operation(summary = "详情查询")
    @GetMapping("/detail/{id}")
    public R<WmsBarcode> getById(@PathVariable Long id) {
        return R.ok(barcodeService.getById(id));
    }

    @Operation(summary = "根据条码查询")
    @GetMapping("/scan/{barcode}")
    public R<WmsBarcode> getByBarcode(@PathVariable String barcode) {
        return R.ok(barcodeService.getByBarcode(barcode));
    }

    @Operation(summary = "新增")
    @PostMapping
    @SaCheckPermission("wms:barcode:add")
    @OperateType.Log(title = "新增", operateType = OperateType.INSERT, module = "wms", targetType = "barcode")
    public R<Void> save(@RequestBody WmsBarcode barcode) {
        barcodeService.save(barcode);
        return R.ok();
    }

    @Operation(summary = "修改")
    @PutMapping
    @SaCheckPermission("wms:barcode:edit")
    @OperateType.Log(title = "修改", operateType = OperateType.UPDATE, module = "wms", targetType = "barcode")
    public R<Void> update(@RequestBody WmsBarcode barcode) {
        barcodeService.update(barcode);
        return R.ok();
    }

    @Operation(summary = "删除")
    @PostMapping("/delete/{id}")
    @SaCheckPermission("wms:barcode:delete")
    @OperateType.Log(title = "删除", operateType = OperateType.DELETE, module = "wms", targetType = "barcode")
    public R<Void> delete(@PathVariable Long id) {
        barcodeService.delete(id);
        return R.ok();
    }

    @Operation(summary = "生成条码")
    @PostMapping("/generate")
    @SaCheckPermission("wms:barcode:generate")
    @OperateType.Log(title = "生成条码", operateType = OperateType.INSERT, module = "wms", targetType = "barcode")
    public R<String> generateBarcode(@RequestParam Long productId, @RequestParam Integer barcodeType) {
        return R.ok(barcodeService.generateBarcode(productId, barcodeType));
    }
}
