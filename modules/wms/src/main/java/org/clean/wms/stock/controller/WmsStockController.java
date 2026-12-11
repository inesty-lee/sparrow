package org.clean.wms.stock.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.query.WmsStockQuery;
import org.clean.wms.stock.service.WmsStockService;
import org.clean.wms.stock.vo.WmsStockVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/stock")
@RequiredArgsConstructor
@Tag(name = "库存管理")
public class WmsStockController {

    private final WmsStockService stockService;

    @GetMapping("page")
    @Operation(summary = "库存-分页查询")
    public R<Page<WmsStockVO>> page(Page<WmsStockVO> page, WmsStockQuery query) {
        return R.ok(stockService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "库存-列表查询")
    public R<List<WmsStockVO>> list(WmsStockQuery query) {
        return R.ok(stockService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "库存-详情")
    public R<WmsStock> detail(@PathVariable Serializable id) {
        return R.ok(stockService.getById(id));
    }

    @GetMapping("record/page")
    @Operation(summary = "库存流水-分页查询")
    public R<Page<WmsStockRecord>> recordPage(Page<WmsStockRecord> page, WmsStockQuery query) {
        return R.ok(stockService.recordPage(page, query));
    }

    @PostMapping("adjust")
    @SaCheckPermission("wms:stock:adjust")
    @Operation(summary = "库存-调整")
    @OperateType.Log(title = "库存-调整", operateType = OperateType.UPDATE, module = "wms", targetType = "stock")
    public R<?> adjust(@RequestBody WmsStockAdjustDTO dto) {
        stockService.adjust(dto);
        return R.ok("调整成功");
    }
}
