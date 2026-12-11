package org.clean.wms.report.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.report.service.WmsReportService;
import org.clean.wms.report.vo.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("wms/report")
@RequiredArgsConstructor
@Tag(name = "报表统计")
public class WmsReportController {

    private final WmsReportService reportService;

    @GetMapping("stock/overview")
    @Operation(summary = "库存概览")
    public R<StockOverviewVO> stockOverview() {
        return R.ok(reportService.getStockOverview());
    }

    @GetMapping("stock/by-warehouse")
    @Operation(summary = "按仓库统计库存")
    public R<List<StockByWarehouseVO>> stockByWarehouse() {
        return R.ok(reportService.getStockByWarehouse());
    }

    @GetMapping("stock/low-stock")
    @Operation(summary = "低库存预警商品")
    public R<List<LowStockVO>> lowStock() {
        return R.ok(reportService.getLowStockProducts());
    }

    @GetMapping("inbound/summary")
    @Operation(summary = "入库统计")
    public R<InboundSummaryVO> inboundSummary(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getInboundSummary(startDate, endDate));
    }

    @GetMapping("outbound/summary")
    @Operation(summary = "出库统计")
    public R<OutboundSummaryVO> outboundSummary(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getOutboundSummary(startDate, endDate));
    }

    @GetMapping("purchase/summary")
    @Operation(summary = "采购统计")
    public R<PurchaseSummaryVO> purchaseSummary(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getPurchaseSummary(startDate, endDate));
    }

    @GetMapping("sale/summary")
    @Operation(summary = "销售统计")
    public R<SaleSummaryVO> saleSummary(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getSaleSummary(startDate, endDate));
    }

    @GetMapping("trend/monthly")
    @Operation(summary = "月度出入库趋势")
    public R<List<MonthlyTrendVO>> monthlyTrend(@RequestParam(defaultValue = "6") Integer months) {
        return R.ok(reportService.getMonthlyTrend(months));
    }

    @GetMapping("stock/record/page")
    @Operation(summary = "库存记录分页")
    public R<Page<StockRecordVO>> stockRecordPage(
            Page<StockRecordVO> page,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Integer recordType,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getStockRecordPage(page, warehouseId, productId, recordType, startDate, endDate));
    }

    @GetMapping("purchase/detail/page")
    @Operation(summary = "采购明细分页")
    public R<Page<PurchaseDetailVO>> purchaseDetailPage(
            Page<PurchaseDetailVO> page,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getPurchaseDetailPage(page, warehouseId, productId, startDate, endDate));
    }

    @GetMapping("purchase/product-rank")
    @Operation(summary = "采购商品排名")
    public R<List<ProductRankVO>> purchaseProductRank(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(reportService.getPurchaseProductRank(startDate, endDate, limit));
    }

    @GetMapping("sale/detail/page")
    @Operation(summary = "销售明细分页")
    public R<Page<SaleDetailVO>> saleDetailPage(
            Page<SaleDetailVO> page,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return R.ok(reportService.getSaleDetailPage(page, warehouseId, productId, customerId, startDate, endDate));
    }

    @GetMapping("sale/product-rank")
    @Operation(summary = "销售商品排名")
    public R<List<ProductRankVO>> saleProductRank(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(reportService.getSaleProductRank(startDate, endDate, limit));
    }
}
