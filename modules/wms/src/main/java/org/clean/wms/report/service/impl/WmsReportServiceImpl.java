package org.clean.wms.report.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.purchase.mapper.WmsPurchaseMapper;
import org.clean.wms.report.service.WmsReportService;
import org.clean.wms.report.vo.*;
import org.clean.wms.sale.mapper.WmsSaleMapper;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.warehouse.mapper.WmsWarehouseMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.clean.wms.stock.entity.table.WmsStockRecordTableDef.WMS_STOCK_RECORD;

@Service
@RequiredArgsConstructor
public class WmsReportServiceImpl implements WmsReportService {

    private final JdbcTemplate jdbcTemplate;
    private final WmsProductMapper productMapper;
    private final WmsWarehouseMapper warehouseMapper;
    private final WmsStockMapper stockMapper;
    private final WmsPurchaseMapper purchaseMapper;
    private final WmsSaleMapper saleMapper;

    @Override
    public StockOverviewVO getStockOverview() {
        StockOverviewVO vo = new StockOverviewVO();

        Long productCount = productMapper.selectCountByQuery(null);
        vo.setTotalProducts(productCount != null ? productCount.intValue() : 0);

        Long warehouseCount = warehouseMapper.selectCountByQuery(null);
        vo.setTotalWarehouses(warehouseCount != null ? warehouseCount.intValue() : 0);

        String stockSql = "SELECT COALESCE(SUM(quantity), 0) as qty, COALESCE(SUM(quantity * cost_price), 0) as amt FROM wms_stock WHERE deleted = 0";
        Map<String, Object> stockResult = jdbcTemplate.queryForMap(stockSql);
        vo.setTotalStockQuantity(new BigDecimal(stockResult.get("qty").toString()));
        vo.setTotalStockAmount(new BigDecimal(stockResult.get("amt").toString()));

        String lowStockSql = "SELECT COUNT(*) as cnt FROM wms_product p LEFT JOIN wms_stock s ON p.id = s.product_id WHERE p.deleted = 0 AND (s.quantity IS NULL OR s.quantity < p.min_stock)";
        Long lowStockCount = jdbcTemplate.queryForObject(lowStockSql, Long.class);
        vo.setLowStockCount(lowStockCount != null ? lowStockCount.intValue() : 0);

        String alertSql = "SELECT COUNT(*) FROM wms_stock_alert WHERE status = 0 AND deleted = 0";
        Long alertCount = jdbcTemplate.queryForObject(alertSql, Long.class);
        vo.setAlertCount(alertCount != null ? alertCount.intValue() : 0);

        return vo;
    }

    @Override
    public List<StockByWarehouseVO> getStockByWarehouse() {
        String sql = "SELECT w.id as warehouseId, w.name as warehouseName, " +
                "COUNT(DISTINCT s.product_id) as productCount, " +
                "COALESCE(SUM(s.quantity), 0) as totalQuantity, " +
                "COALESCE(SUM(s.quantity * s.cost_price), 0) as totalAmount " +
                "FROM wms_warehouse w " +
                "LEFT JOIN wms_stock s ON w.id = s.warehouse_id AND s.deleted = 0 " +
                "WHERE w.deleted = 0 " +
                "GROUP BY w.id, w.name";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StockByWarehouseVO vo = new StockByWarehouseVO();
            vo.setWarehouseId(rs.getLong("warehouseId"));
            vo.setWarehouseName(rs.getString("warehouseName"));
            vo.setProductCount(rs.getInt("productCount"));
            vo.setTotalQuantity(rs.getBigDecimal("totalQuantity"));
            vo.setTotalAmount(rs.getBigDecimal("totalAmount"));
            return vo;
        });
    }

    @Override
    public List<LowStockVO> getLowStockProducts() {
        String sql = "SELECT p.id as productId, p.code as productCode, p.name as productName, " +
                "w.id as warehouseId, w.name as warehouseName, " +
                "COALESCE(s.quantity, 0) as currentStock, p.min_stock as minStock, " +
                "p.min_stock - COALESCE(s.quantity, 0) as shortage " +
                "FROM wms_product p " +
                "LEFT JOIN wms_stock s ON p.id = s.product_id AND s.deleted = 0 " +
                "LEFT JOIN wms_warehouse w ON s.warehouse_id = w.id AND w.deleted = 0 " +
                "WHERE p.deleted = 0 AND p.min_stock > 0 " +
                "AND (s.quantity IS NULL OR s.quantity < p.min_stock) " +
                "ORDER BY shortage DESC LIMIT 20";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            LowStockVO vo = new LowStockVO();
            vo.setProductId(rs.getLong("productId"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setProductName(rs.getString("productName"));
            vo.setWarehouseId(rs.getLong("warehouseId"));
            vo.setWarehouseName(rs.getString("warehouseName"));
            vo.setCurrentStock(rs.getBigDecimal("currentStock"));
            vo.setMinStock(rs.getBigDecimal("minStock"));
            vo.setShortage(rs.getBigDecimal("shortage"));
            return vo;
        });
    }

    @Override
    public Page<StockRecordVO> getStockRecordPage(Page<StockRecordVO> page, Long warehouseId, Long productId, Integer recordType, LocalDate startDate, LocalDate endDate) {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT r.id, p.name as productName, p.code as productCode, w.name as warehouseName, " +
                "r.order_type as orderType, r.order_no as orderNo, r.record_type as recordType, " +
                "r.quantity, r.before_quantity as beforeQuantity, r.after_quantity as afterQuantity, " +
                "r.amount, r.create_time as createTime " +
                "FROM wms_stock_record r " +
                "LEFT JOIN wms_product p ON r.product_id = p.id " +
                "LEFT JOIN wms_warehouse w ON r.warehouse_id = w.id " +
                "WHERE r.deleted = 0 "
        );

        List<Object> params = new ArrayList<>();

        if (warehouseId != null) {
            sqlBuilder.append("AND r.warehouse_id = ? ");
            params.add(warehouseId);
        }
        if (productId != null) {
            sqlBuilder.append("AND r.product_id = ? ");
            params.add(productId);
        }
        if (recordType != null) {
            sqlBuilder.append("AND r.record_type = ? ");
            params.add(recordType);
        }
        if (startDate != null) {
            sqlBuilder.append("AND r.create_time >= ? ");
            params.add(startDate.atStartOfDay());
        }
        if (endDate != null) {
            sqlBuilder.append("AND r.create_time < ? ");
            params.add(endDate.plusDays(1).atStartOfDay());
        }

        String countSql = "SELECT COUNT(*) FROM (" + sqlBuilder + ") t";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

        sqlBuilder.append("ORDER BY r.create_time DESC LIMIT ?, ?");
        params.add((page.getPageNumber() - 1) * page.getPageSize());
        params.add(page.getPageSize());

        List<StockRecordVO> records = jdbcTemplate.query(sqlBuilder.toString(), (rs, rowNum) -> {
            StockRecordVO vo = new StockRecordVO();
            vo.setId(rs.getLong("id"));
            vo.setProductName(rs.getString("productName"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setWarehouseName(rs.getString("warehouseName"));
            vo.setOrderType(rs.getString("orderType"));
            vo.setOrderNo(rs.getString("orderNo"));
            vo.setRecordType(rs.getInt("recordType"));
            vo.setQuantity(rs.getBigDecimal("quantity"));
            vo.setBeforeQuantity(rs.getBigDecimal("beforeQuantity"));
            vo.setAfterQuantity(rs.getBigDecimal("afterQuantity"));
            vo.setAmount(rs.getBigDecimal("amount"));
            vo.setCreateTime(rs.getTimestamp("createTime").toLocalDateTime());
            return vo;
        }, params.toArray());

        page.setTotalRow(total != null ? total : 0);
        page.setRecords(records);
        return page;
    }

    @Override
    public InboundSummaryVO getInboundSummary(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        InboundSummaryVO vo = new InboundSummaryVO();

        String purchaseSql = "SELECT COUNT(*) as cnt, COALESCE(SUM(total_amount), 0) as amt FROM wms_purchase WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
        Map<String, Object> purchaseResult = jdbcTemplate.queryForMap(purchaseSql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        String otherInboundSql = "SELECT COUNT(*) as cnt, COALESCE(SUM(total_amount), 0) as amt FROM wms_other_inbound WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
        Map<String, Object> otherResult = jdbcTemplate.queryForMap(otherInboundSql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        int purchaseCount = ((Number) purchaseResult.get("cnt")).intValue();
        int otherCount = ((Number) otherResult.get("cnt")).intValue();

        vo.setTotalOrders(purchaseCount + otherCount);
        vo.setTotalAmount(((BigDecimal) purchaseResult.get("amt")).add((BigDecimal) otherResult.get("amt")));
        vo.setPurchaseCount(purchaseCount);
        vo.setOtherInboundCount(otherCount);

        String qtySql = "SELECT COALESCE(SUM(r.quantity), 0) as qty FROM wms_stock_record r WHERE r.record_type = 1 AND r.create_time BETWEEN ? AND ?";
        BigDecimal totalQty = jdbcTemplate.queryForObject(qtySql, BigDecimal.class, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        vo.setTotalQuantity(totalQty != null ? totalQty : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public OutboundSummaryVO getOutboundSummary(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        OutboundSummaryVO vo = new OutboundSummaryVO();

        String saleSql = "SELECT COUNT(*) as cnt, COALESCE(SUM(total_amount), 0) as amt FROM wms_sale WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
        Map<String, Object> saleResult = jdbcTemplate.queryForMap(saleSql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        String otherOutboundSql = "SELECT COUNT(*) as cnt, COALESCE(SUM(total_amount), 0) as amt FROM wms_other_outbound WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
        Map<String, Object> otherResult = jdbcTemplate.queryForMap(otherOutboundSql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        int saleCount = ((Number) saleResult.get("cnt")).intValue();
        int otherCount = ((Number) otherResult.get("cnt")).intValue();

        vo.setTotalOrders(saleCount + otherCount);
        vo.setTotalAmount(((BigDecimal) saleResult.get("amt")).add((BigDecimal) otherResult.get("amt")));
        vo.setSaleCount(saleCount);
        vo.setOtherOutboundCount(otherCount);

        String qtySql = "SELECT COALESCE(SUM(ABS(r.quantity)), 0) as qty FROM wms_stock_record r WHERE r.record_type = 2 AND r.create_time BETWEEN ? AND ?";
        BigDecimal totalQty = jdbcTemplate.queryForObject(qtySql, BigDecimal.class, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        vo.setTotalQuantity(totalQty != null ? totalQty : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public PurchaseSummaryVO getPurchaseSummary(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        PurchaseSummaryVO vo = new PurchaseSummaryVO();

        String sql = "SELECT COUNT(*) as total, " +
                "COALESCE(SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END), 0) as pending, " +
                "COALESCE(SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END), 0) as completed, " +
                "COALESCE(SUM(total_amount), 0) as amt " +
                "FROM wms_purchase WHERE deleted = 0 AND create_time BETWEEN ? AND ?";

        Map<String, Object> result = jdbcTemplate.queryForMap(sql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        vo.setTotalOrders(((Number) result.get("total")).intValue());
        vo.setPendingCount(((Number) result.get("pending")).intValue());
        vo.setCompletedCount(((Number) result.get("completed")).intValue());
        vo.setTotalAmount((BigDecimal) result.get("amt"));

        String qtySql = "SELECT COALESCE(SUM(pd.quantity), 0) FROM wms_purchase_detail pd " +
                "LEFT JOIN wms_purchase p ON pd.purchase_id = p.id " +
                "WHERE p.deleted = 0 AND p.status = 2 AND p.create_time BETWEEN ? AND ?";
        BigDecimal totalQty = jdbcTemplate.queryForObject(qtySql, BigDecimal.class, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        vo.setTotalQuantity(totalQty != null ? totalQty : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public Page<PurchaseDetailVO> getPurchaseDetailPage(Page<PurchaseDetailVO> page, Long warehouseId, Long productId, LocalDate startDate, LocalDate endDate) {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT p.id as purchaseId, p.order_no as orderNo, w.name as warehouseName, " +
                "p.purchase_date as purchaseDate, pr.name as productName, pr.code as productCode, " +
                "pd.quantity, pd.price, pd.amount, p.status, p.approve_time as approveTime " +
                "FROM wms_purchase_detail pd " +
                "LEFT JOIN wms_purchase p ON pd.purchase_id = p.id " +
                "LEFT JOIN wms_warehouse w ON p.warehouse_id = w.id " +
                "LEFT JOIN wms_product pr ON pd.product_id = pr.id " +
                "WHERE p.deleted = 0 "
        );

        List<Object> params = new ArrayList<>();

        if (warehouseId != null) {
            sqlBuilder.append("AND p.warehouse_id = ? ");
            params.add(warehouseId);
        }
        if (productId != null) {
            sqlBuilder.append("AND pd.product_id = ? ");
            params.add(productId);
        }
        if (startDate != null) {
            sqlBuilder.append("AND p.create_time >= ? ");
            params.add(startDate.atStartOfDay());
        }
        if (endDate != null) {
            sqlBuilder.append("AND p.create_time < ? ");
            params.add(endDate.plusDays(1).atStartOfDay());
        }

        String countSql = "SELECT COUNT(*) FROM (" + sqlBuilder + ") t";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

        sqlBuilder.append("ORDER BY p.create_time DESC LIMIT ?, ?");
        params.add((page.getPageNumber() - 1) * page.getPageSize());
        params.add(page.getPageSize());

        List<PurchaseDetailVO> records = jdbcTemplate.query(sqlBuilder.toString(), (rs, rowNum) -> {
            PurchaseDetailVO vo = new PurchaseDetailVO();
            vo.setPurchaseId(rs.getLong("purchaseId"));
            vo.setOrderNo(rs.getString("orderNo"));
            vo.setWarehouseName(rs.getString("warehouseName"));
            vo.setPurchaseDate(rs.getDate("purchaseDate") != null ? rs.getDate("purchaseDate").toLocalDate() : null);
            vo.setProductName(rs.getString("productName"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setQuantity(rs.getBigDecimal("quantity"));
            vo.setPrice(rs.getBigDecimal("price"));
            vo.setAmount(rs.getBigDecimal("amount"));
            vo.setStatus(rs.getInt("status"));
            vo.setApproveTime(rs.getTimestamp("approveTime") != null ? rs.getTimestamp("approveTime").toLocalDateTime().toLocalDate() : null);
            return vo;
        }, params.toArray());

        page.setTotalRow(total != null ? total : 0);
        page.setRecords(records);
        return page;
    }

    @Override
    public List<ProductRankVO> getPurchaseProductRank(LocalDate startDate, LocalDate endDate, Integer limit) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();
        if (limit == null || limit <= 0) limit = 10;

        String sql = "SELECT pd.product_id as productId, pr.code as productCode, pr.name as productName, " +
                "c.name as categoryName, u.name as unitName, " +
                "SUM(pd.quantity) as totalQuantity, SUM(pd.amount) as totalAmount, " +
                "COUNT(DISTINCT pd.purchase_id) as orderCount " +
                "FROM wms_purchase_detail pd " +
                "LEFT JOIN wms_purchase p ON pd.purchase_id = p.id " +
                "LEFT JOIN wms_product pr ON pd.product_id = pr.id " +
                "LEFT JOIN wms_category c ON pr.category_id = c.id " +
                "LEFT JOIN wms_unit u ON pr.unit_id = u.id " +
                "WHERE p.deleted = 0 AND p.status = 2 AND p.create_time BETWEEN ? AND ? " +
                "GROUP BY pd.product_id, pr.code, pr.name, c.name, u.name " +
                "ORDER BY totalAmount DESC LIMIT ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProductRankVO vo = new ProductRankVO();
            vo.setProductId(rs.getLong("productId"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setProductName(rs.getString("productName"));
            vo.setCategoryName(rs.getString("categoryName"));
            vo.setUnitName(rs.getString("unitName"));
            vo.setTotalQuantity(rs.getBigDecimal("totalQuantity"));
            vo.setTotalAmount(rs.getBigDecimal("totalAmount"));
            vo.setOrderCount(rs.getInt("orderCount"));
            return vo;
        }, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay(), limit);
    }

    @Override
    public SaleSummaryVO getSaleSummary(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        SaleSummaryVO vo = new SaleSummaryVO();

        String sql = "SELECT COUNT(*) as total, " +
                "COALESCE(SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END), 0) as pending, " +
                "COALESCE(SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END), 0) as completed, " +
                "COALESCE(SUM(total_amount), 0) as amt " +
                "FROM wms_sale WHERE deleted = 0 AND create_time BETWEEN ? AND ?";

        Map<String, Object> result = jdbcTemplate.queryForMap(sql, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        vo.setTotalOrders(((Number) result.get("total")).intValue());
        vo.setPendingCount(((Number) result.get("pending")).intValue());
        vo.setCompletedCount(((Number) result.get("completed")).intValue());
        vo.setTotalAmount((BigDecimal) result.get("amt"));

        String qtySql = "SELECT COALESCE(SUM(sd.quantity), 0) FROM wms_sale_detail sd " +
                "LEFT JOIN wms_sale s ON sd.sale_id = s.id " +
                "WHERE s.deleted = 0 AND s.status = 2 AND s.create_time BETWEEN ? AND ?";
        BigDecimal totalQty = jdbcTemplate.queryForObject(qtySql, BigDecimal.class, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        vo.setTotalQuantity(totalQty != null ? totalQty : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public Page<SaleDetailVO> getSaleDetailPage(Page<SaleDetailVO> page, Long warehouseId, Long productId, Long customerId, LocalDate startDate, LocalDate endDate) {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT s.id as saleId, s.order_no as orderNo, w.name as warehouseName, c.name as customerName, " +
                "s.sale_date as saleDate, pr.name as productName, pr.code as productCode, " +
                "sd.quantity, sd.price, sd.amount, s.status, s.approve_time as approveTime " +
                "FROM wms_sale_detail sd " +
                "LEFT JOIN wms_sale s ON sd.sale_id = s.id " +
                "LEFT JOIN wms_warehouse w ON s.warehouse_id = w.id " +
                "LEFT JOIN wms_customer c ON s.customer_id = c.id " +
                "LEFT JOIN wms_product pr ON sd.product_id = pr.id " +
                "WHERE s.deleted = 0 "
        );

        List<Object> params = new ArrayList<>();

        if (warehouseId != null) {
            sqlBuilder.append("AND s.warehouse_id = ? ");
            params.add(warehouseId);
        }
        if (productId != null) {
            sqlBuilder.append("AND sd.product_id = ? ");
            params.add(productId);
        }
        if (customerId != null) {
            sqlBuilder.append("AND s.customer_id = ? ");
            params.add(customerId);
        }
        if (startDate != null) {
            sqlBuilder.append("AND s.create_time >= ? ");
            params.add(startDate.atStartOfDay());
        }
        if (endDate != null) {
            sqlBuilder.append("AND s.create_time < ? ");
            params.add(endDate.plusDays(1).atStartOfDay());
        }

        String countSql = "SELECT COUNT(*) FROM (" + sqlBuilder + ") t";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

        sqlBuilder.append("ORDER BY s.create_time DESC LIMIT ?, ?");
        params.add((page.getPageNumber() - 1) * page.getPageSize());
        params.add(page.getPageSize());

        List<SaleDetailVO> records = jdbcTemplate.query(sqlBuilder.toString(), (rs, rowNum) -> {
            SaleDetailVO vo = new SaleDetailVO();
            vo.setSaleId(rs.getLong("saleId"));
            vo.setOrderNo(rs.getString("orderNo"));
            vo.setWarehouseName(rs.getString("warehouseName"));
            vo.setCustomerName(rs.getString("customerName"));
            vo.setSaleDate(rs.getDate("saleDate") != null ? rs.getDate("saleDate").toLocalDate() : null);
            vo.setProductName(rs.getString("productName"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setQuantity(rs.getBigDecimal("quantity"));
            vo.setPrice(rs.getBigDecimal("price"));
            vo.setAmount(rs.getBigDecimal("amount"));
            vo.setStatus(rs.getInt("status"));
            vo.setApproveTime(rs.getTimestamp("approveTime") != null ? rs.getTimestamp("approveTime").toLocalDateTime().toLocalDate() : null);
            return vo;
        }, params.toArray());

        page.setTotalRow(total != null ? total : 0);
        page.setRecords(records);
        return page;
    }

    @Override
    public List<ProductRankVO> getSaleProductRank(LocalDate startDate, LocalDate endDate, Integer limit) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();
        if (limit == null || limit <= 0) limit = 10;

        String sql = "SELECT sd.product_id as productId, pr.code as productCode, pr.name as productName, " +
                "c.name as categoryName, u.name as unitName, " +
                "SUM(sd.quantity) as totalQuantity, SUM(sd.amount) as totalAmount, " +
                "COUNT(DISTINCT sd.sale_id) as orderCount " +
                "FROM wms_sale_detail sd " +
                "LEFT JOIN wms_sale s ON sd.sale_id = s.id " +
                "LEFT JOIN wms_product pr ON sd.product_id = pr.id " +
                "LEFT JOIN wms_category c ON pr.category_id = c.id " +
                "LEFT JOIN wms_unit u ON pr.unit_id = u.id " +
                "WHERE s.deleted = 0 AND s.status = 2 AND s.create_time BETWEEN ? AND ? " +
                "GROUP BY sd.product_id, pr.code, pr.name, c.name, u.name " +
                "ORDER BY totalAmount DESC LIMIT ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProductRankVO vo = new ProductRankVO();
            vo.setProductId(rs.getLong("productId"));
            vo.setProductCode(rs.getString("productCode"));
            vo.setProductName(rs.getString("productName"));
            vo.setCategoryName(rs.getString("categoryName"));
            vo.setUnitName(rs.getString("unitName"));
            vo.setTotalQuantity(rs.getBigDecimal("totalQuantity"));
            vo.setTotalAmount(rs.getBigDecimal("totalAmount"));
            vo.setOrderCount(rs.getInt("orderCount"));
            return vo;
        }, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay(), limit);
    }

    @Override
    public List<MonthlyTrendVO> getMonthlyTrend(Integer months) {
        if (months == null || months <= 0) months = 6;

        List<MonthlyTrendVO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthStart = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            MonthlyTrendVO vo = new MonthlyTrendVO();
            vo.setMonth(monthStart.format(formatter));

            String purchaseSql = "SELECT COALESCE(SUM(total_amount), 0) FROM wms_purchase WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
            BigDecimal purchaseAmt = jdbcTemplate.queryForObject(purchaseSql, BigDecimal.class, monthStart.atStartOfDay(), monthEnd.plusDays(1).atStartOfDay());
            vo.setPurchaseAmount(purchaseAmt != null ? purchaseAmt : BigDecimal.ZERO);

            String saleSql = "SELECT COALESCE(SUM(total_amount), 0) FROM wms_sale WHERE deleted = 0 AND status = 2 AND create_time BETWEEN ? AND ?";
            BigDecimal saleAmt = jdbcTemplate.queryForObject(saleSql, BigDecimal.class, monthStart.atStartOfDay(), monthEnd.plusDays(1).atStartOfDay());
            vo.setSaleAmount(saleAmt != null ? saleAmt : BigDecimal.ZERO);

            String inboundSql = "SELECT COALESCE(SUM(ABS(quantity)), 0) FROM wms_stock_record WHERE record_type = 1 AND create_time BETWEEN ? AND ?";
            BigDecimal inboundQty = jdbcTemplate.queryForObject(inboundSql, BigDecimal.class, monthStart.atStartOfDay(), monthEnd.plusDays(1).atStartOfDay());
            vo.setInboundAmount(inboundQty != null ? inboundQty : BigDecimal.ZERO);

            String outboundSql = "SELECT COALESCE(SUM(ABS(quantity)), 0) FROM wms_stock_record WHERE record_type = 2 AND create_time BETWEEN ? AND ?";
            BigDecimal outboundQty = jdbcTemplate.queryForObject(outboundSql, BigDecimal.class, monthStart.atStartOfDay(), monthEnd.plusDays(1).atStartOfDay());
            vo.setOutboundAmount(outboundQty != null ? outboundQty : BigDecimal.ZERO);

            result.add(vo);
        }

        return result;
    }
}
