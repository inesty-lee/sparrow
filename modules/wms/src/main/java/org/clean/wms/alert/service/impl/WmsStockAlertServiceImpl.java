package org.clean.wms.alert.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.alert.dto.WmsStockAlertSaveDTO;
import org.clean.wms.alert.entity.WmsStockAlert;
import org.clean.wms.alert.mapper.WmsStockAlertMapper;
import org.clean.wms.alert.query.WmsStockAlertQuery;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.warehouse.mapper.WmsWarehouseMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.clean.wms.alert.entity.table.WmsStockAlertTableDef.WMS_STOCK_ALERT;
import static org.clean.wms.stock.entity.table.WmsStockTableDef.WMS_STOCK;

@Service
@RequiredArgsConstructor
public class WmsStockAlertServiceImpl implements WmsStockAlertService {

    private final WmsStockAlertMapper alertMapper;
    private final WmsStockMapper stockMapper;
    private final WmsProductMapper productMapper;
    private final WmsWarehouseMapper warehouseMapper;

    @Override
    public Page<WmsStockAlert> page(Page<WmsStockAlert> page, WmsStockAlertQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_ALERT)
                .where(WMS_STOCK_ALERT.ID.isNotNull());

        if (query.getProductId() != null) {
            qw.and(WMS_STOCK_ALERT.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK_ALERT.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getAlertType() != null) {
            qw.and(WMS_STOCK_ALERT.ALERT_TYPE.eq(query.getAlertType()));
        }
        if (query.getAlertLevel() != null) {
            qw.and(WMS_STOCK_ALERT.ALERT_LEVEL.eq(query.getAlertLevel()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_STOCK_ALERT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_STOCK_ALERT.CREATE_TIME.desc());
        return alertMapper.paginate(page, qw);
    }

    @Override
    public List<WmsStockAlert> list(WmsStockAlertQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_ALERT)
                .where(WMS_STOCK_ALERT.ID.isNotNull());

        if (query.getProductId() != null) {
            qw.and(WMS_STOCK_ALERT.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK_ALERT.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getAlertType() != null) {
            qw.and(WMS_STOCK_ALERT.ALERT_TYPE.eq(query.getAlertType()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_STOCK_ALERT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_STOCK_ALERT.CREATE_TIME.desc());
        return alertMapper.selectListByQuery(qw);
    }

    @Override
    public WmsStockAlert getById(Serializable id) {
        return alertMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsStockAlertSaveDTO dto) {
        WmsStockAlert alert = new WmsStockAlert();
        BeanUtil.copyProperties(dto, alert);
        alert.setStatus(0);
        alert.setCreateTime(LocalDateTime.now());
        alertMapper.insert(alert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsStockAlertSaveDTO dto) {
        WmsStockAlert alert = alertMapper.selectOneById(dto.getId());
        if (alert == null) {
            throw new RuntimeException("预警记录不存在");
        }
        BeanUtil.copyProperties(dto, alert);
        alert.setUpdateTime(LocalDateTime.now());
        alertMapper.update(alert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        alertMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id) {
        WmsStockAlert alert = alertMapper.selectOneById(id);
        if (alert == null) {
            throw new RuntimeException("预警记录不存在");
        }
        alert.setStatus(1);
        alert.setUpdateTime(LocalDateTime.now());
        alertMapper.update(alert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkStockAlert() {
        List<WmsStock> stocks = stockMapper.selectAll();
        List<WmsStockAlert> alerts = new ArrayList<>();

        for (WmsStock stock : stocks) {
            WmsProduct product = productMapper.selectOneById(stock.getProductId());
            if (product == null) continue;

            BigDecimal minStock = product.getMinStock();
            BigDecimal maxStock = product.getMaxStock();
            BigDecimal currentStock = stock.getQuantity();

            if (minStock != null && currentStock.compareTo(minStock) < 0) {
                WmsStockAlert alert = createAlert(stock, product, currentStock, minStock, 1, 2);
                alerts.add(alert);
            } else if (maxStock != null && currentStock.compareTo(maxStock) > 0) {
                WmsStockAlert alert = createAlert(stock, product, currentStock, maxStock, 2, 1);
                alerts.add(alert);
            }
        }

        if (!alerts.isEmpty()) {
            alertMapper.insertBatch(alerts);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkStockAlert(Long productId, Long warehouseId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_STOCK.PRODUCT_ID.eq(productId))
                .and(WMS_STOCK.WAREHOUSE_ID.eq(warehouseId));
        WmsStock stock = stockMapper.selectOneByQuery(qw);
        if (stock == null) return;

        WmsProduct product = productMapper.selectOneById(productId);
        if (product == null) return;

        BigDecimal minStock = product.getMinStock();
        BigDecimal maxStock = product.getMaxStock();
        BigDecimal currentStock = stock.getQuantity();

        if (minStock != null && currentStock.compareTo(minStock) < 0) {
            WmsStockAlert alert = createAlert(stock, product, currentStock, minStock, 1, 2);
            alertMapper.insert(alert);
        } else if (maxStock != null && currentStock.compareTo(maxStock) > 0) {
            WmsStockAlert alert = createAlert(stock, product, currentStock, maxStock, 2, 1);
            alertMapper.insert(alert);
        }
    }

    @Override
    public List<WmsStockAlert> getUnhandleAlerts() {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_ALERT)
                .where(WMS_STOCK_ALERT.STATUS.eq(0))
                .orderBy(WMS_STOCK_ALERT.CREATE_TIME.desc());
        return alertMapper.selectListByQuery(qw);
    }

    private WmsStockAlert createAlert(WmsStock stock, WmsProduct product, 
                                     BigDecimal currentStock, BigDecimal threshold, 
                                     int alertType, int alertLevel) {
        WmsStockAlert alert = new WmsStockAlert();
        alert.setProductId(stock.getProductId());
        alert.setWarehouseId(stock.getWarehouseId());
        alert.setCurrentStock(currentStock);
        alert.setMinStock(product.getMinStock());
        alert.setMaxStock(product.getMaxStock());
        alert.setAlertType(alertType);
        alert.setAlertLevel(alertLevel);
        alert.setStatus(0);
        alert.setCreateTime(LocalDateTime.now());
        return alert;
    }
}
