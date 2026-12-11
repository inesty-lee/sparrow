package org.clean.wms.mobile.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.barcode.entity.WmsBarcode;
import org.clean.wms.barcode.service.WmsBarcodeService;
import org.clean.wms.check.dto.WmsStockCheckSaveDTO;
import org.clean.wms.check.entity.WmsStockCheck;
import org.clean.wms.check.service.WmsStockCheckService;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.query.WmsStockQuery;
import org.clean.wms.stock.service.WmsStockService;
import org.clean.wms.stock.vo.WmsStockVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "移动端-库存管理")
@RestController
@RequestMapping("/mobile/wms")
@RequiredArgsConstructor
public class MobileWmsController {

    private final WmsStockService stockService;
    private final WmsBarcodeService barcodeService;
    private final WmsStockCheckService checkService;

    @Operation(summary = "库存查询")
    @GetMapping("/stock/list")
    public R<List<WmsStockVO>> stockList(WmsStockQuery query) {
        return R.ok(stockService.list(query));
    }

    @Operation(summary = "库存分页查询")
    @GetMapping("/stock/page")
    public R<Page<WmsStockVO>> stockPage(Page<WmsStockVO> page, WmsStockQuery query) {
        return R.ok(stockService.page(page, query));
    }

    @Operation(summary = "库存详情")
    @GetMapping("/stock/{id}")
    public R<WmsStock> stockDetail(@PathVariable Long id) {
        return R.ok(stockService.getById(id));
    }

    @Operation(summary = "库存流水查询")
    @GetMapping("/stock/record")
    public R<Page<WmsStockRecord>> stockRecord(Page<WmsStockRecord> page, WmsStockQuery query) {
        return R.ok(stockService.recordPage(page, query));
    }

    @Operation(summary = "条码扫描查询")
    @GetMapping("/barcode/scan")
    public R<WmsBarcode> scanBarcode(@RequestParam String barcode) {
        WmsBarcode barcodeEntity = barcodeService.getByBarcode(barcode);
        if (barcodeEntity == null) {
            return R.fail("条码不存在");
        }
        return R.ok(barcodeEntity);
    }

    @Operation(summary = "快速盘点")
    @PostMapping("/check/quick")
    @OperateType.Log(title = "快速盘点", operateType = OperateType.UPDATE, module = "wms", targetType = "mobile")
    public R<Void> quickCheck(@RequestBody WmsStockCheckSaveDTO dto) {
        checkService.save(dto);
        return R.ok();
    }

    @Operation(summary = "盘点单列表")
    @GetMapping("/check/list")
    public R<List<WmsStockCheck>> checkList() {
        return R.ok(checkService.list(new org.clean.wms.check.query.WmsStockCheckQuery()));
    }
}
