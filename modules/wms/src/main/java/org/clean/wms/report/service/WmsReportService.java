package org.clean.wms.report.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.report.vo.*;

import java.time.LocalDate;
import java.util.List;

public interface WmsReportService {

    StockOverviewVO getStockOverview();

    List<StockByWarehouseVO> getStockByWarehouse();

    List<LowStockVO> getLowStockProducts();

    Page<StockRecordVO> getStockRecordPage(Page<StockRecordVO> page, Long warehouseId, Long productId, Integer recordType, LocalDate startDate, LocalDate endDate);

    InboundSummaryVO getInboundSummary(LocalDate startDate, LocalDate endDate);

    OutboundSummaryVO getOutboundSummary(LocalDate startDate, LocalDate endDate);

    PurchaseSummaryVO getPurchaseSummary(LocalDate startDate, LocalDate endDate);

    Page<PurchaseDetailVO> getPurchaseDetailPage(Page<PurchaseDetailVO> page, Long warehouseId, Long productId, LocalDate startDate, LocalDate endDate);

    List<ProductRankVO> getPurchaseProductRank(LocalDate startDate, LocalDate endDate, Integer limit);

    SaleSummaryVO getSaleSummary(LocalDate startDate, LocalDate endDate);

    Page<SaleDetailVO> getSaleDetailPage(Page<SaleDetailVO> page, Long warehouseId, Long productId, Long customerId, LocalDate startDate, LocalDate endDate);

    List<ProductRankVO> getSaleProductRank(LocalDate startDate, LocalDate endDate, Integer limit);

    List<MonthlyTrendVO> getMonthlyTrend(Integer months);
}
