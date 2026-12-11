package org.clean.wms.sale.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.utils.ExceptionUtil;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.sale.dto.WmsSaleItemDTO;
import org.clean.wms.sale.dto.WmsSaleSaveDTO;
import org.clean.wms.sale.entity.WmsSale;
import org.clean.wms.sale.entity.WmsSaleDetail;
import org.clean.wms.sale.mapper.WmsSaleDetailMapper;
import org.clean.wms.sale.mapper.WmsSaleMapper;
import org.clean.wms.sale.query.WmsSaleQuery;
import org.clean.wms.sale.service.WmsSaleService;
import org.clean.wms.sale.vo.WmsSaleDetailVO;
import org.clean.wms.sale.vo.WmsSaleVO;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.stock.mapper.WmsStockRecordMapper;
import org.clean.wms.warehouse.entity.WmsWarehouse;
import org.clean.wms.warehouse.mapper.WmsWarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.clean.wms.sale.entity.table.WmsSaleTableDef.WMS_SALE;
import static org.clean.wms.sale.entity.table.WmsSaleDetailTableDef.WMS_SALE_DETAIL;
import static org.clean.wms.warehouse.entity.table.WmsWarehouseTableDef.WMS_WAREHOUSE;
import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.product.entity.table.WmsUnitTableDef.WMS_UNIT;
import static org.clean.wms.product.entity.table.WmsCategoryTableDef.WMS_CATEGORY;

@Service
@RequiredArgsConstructor
public class WmsSaleServiceImpl implements WmsSaleService {

    private final WmsSaleMapper saleMapper;
    private final WmsSaleDetailMapper saleDetailMapper;
    private final WmsProductMapper productMapper;
    private final WmsWarehouseMapper warehouseMapper;
    private final WmsStockMapper stockMapper;
    private final WmsStockRecordMapper stockRecordMapper;
    private final WmsStockAlertService stockAlertService;

    @Override
    public Page<WmsSaleVO> page(Page<WmsSaleVO> page, WmsSaleQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_SALE.ALL_COLUMNS,
                        WMS_WAREHOUSE.NAME.as("warehouseName")
                )
                .from(WMS_SALE)
                .leftJoin(WMS_WAREHOUSE).on(WMS_SALE.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .where(WMS_SALE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_SALE.ORDER_NO.like(query.getOrderNo()));
        }
        if (StrUtil.isNotBlank(query.getCustomerName())) {
            qw.and(WMS_SALE.CUSTOMER_NAME.like(query.getCustomerName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_SALE.STATUS.eq(query.getStatus()));
        }
        if (StrUtil.isNotBlank(query.getOrderDateStart())) {
            qw.and(WMS_SALE.ORDER_DATE.ge(query.getOrderDateStart()));
        }
        if (StrUtil.isNotBlank(query.getOrderDateEnd())) {
            qw.and(WMS_SALE.ORDER_DATE.le(query.getOrderDateEnd()));
        }

        qw.orderBy(WMS_SALE.CREATE_TIME.desc());
        return saleMapper.paginateAs(page.getPageNumber(), page.getPageSize(), qw, WmsSaleVO.class);
    }

    @Override
    public List<WmsSale> list(WmsSaleQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_SALE)
                .where(WMS_SALE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_SALE.ORDER_NO.like(query.getOrderNo()));
        }
        if (StrUtil.isNotBlank(query.getCustomerName())) {
            qw.and(WMS_SALE.CUSTOMER_NAME.like(query.getCustomerName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_SALE.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_SALE.CREATE_TIME.desc());
        return saleMapper.selectListByQuery(qw);
    }

    @Override
    public WmsSale getById(Serializable id) {
        return saleMapper.selectOneById(id);
    }

    @Override
    public WmsSaleVO getDetailById(Serializable id) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_SALE.ALL_COLUMNS,
                        WMS_WAREHOUSE.NAME.as("warehouseName")
                )
                .from(WMS_SALE)
                .leftJoin(WMS_WAREHOUSE).on(WMS_SALE.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .where(WMS_SALE.ID.eq(id));

        WmsSaleVO vo = saleMapper.selectOneByQueryAs(qw, WmsSaleVO.class);
        if (vo == null) {
            return null;
        }

        QueryWrapper detailQw = QueryWrapper.create()
                .select(
                        WMS_SALE_DETAIL.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.CODE.as("productCode"),
                        WMS_PRODUCT.SPEC.as("spec"),
                        WMS_WAREHOUSE.NAME.as("warehouseName"),
                        WMS_UNIT.NAME.as("unit"),
                        WMS_CATEGORY.NAME.as("categoryName")
                )
                .from(WMS_SALE_DETAIL)
                .leftJoin(WMS_PRODUCT).on(WMS_SALE_DETAIL.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_SALE_DETAIL.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .leftJoin(WMS_UNIT).on(WMS_SALE_DETAIL.UNIT_ID.eq(WMS_UNIT.ID))
                .leftJoin(WMS_CATEGORY).on(WMS_PRODUCT.CATEGORY_ID.eq(WMS_CATEGORY.ID))
                .where(WMS_SALE_DETAIL.SALE_ID.eq(id));

        List<WmsSaleDetailVO> itemVOs = saleDetailMapper.selectListByQueryAs(detailQw, WmsSaleDetailVO.class);
        
        for (WmsSaleDetailVO detailVO : itemVOs) {
            BigDecimal subtotal = (detailVO.getQuantity() != null ? detailVO.getQuantity() : BigDecimal.ZERO)
                    .multiply(detailVO.getPrice() != null ? detailVO.getPrice() : BigDecimal.ZERO);
            detailVO.setSubtotal(subtotal);
        }
        
        vo.setItems(itemVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsSaleSaveDTO dto) {
        WmsSale sale = new WmsSale();
        BeanUtil.copyProperties(dto, sale);

        sale.setOrderNo(generateOrderNo());
        sale.setStatus(0);
        sale.setOrderDate(dto.getOrderDate() != null ? dto.getOrderDate() : LocalDate.now());
        sale.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO);
        sale.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        sale.setPaidAmount(dto.getPaidAmount() != null ? dto.getPaidAmount() : BigDecimal.ZERO);
        sale.setCreateTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                sale.setCreateUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        saleMapper.insert(sale);

        BigDecimal totalAmount = saveItems(sale.getId(), dto.getItems());
        
        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            sale.setTotalAmount(totalAmount);
            saleMapper.update(sale);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsSaleSaveDTO dto) {
        WmsSale sale = saleMapper.selectOneById(dto.getId());
        if (sale == null) {
            throw new RuntimeException("销售单不存在");
        }

        BeanUtil.copyProperties(dto, sale);
        sale.setUpdateTime(LocalDateTime.now());
        saleMapper.update(sale);

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsSaleDetail::getSaleId).eq(sale.getId());
        List<WmsSaleDetail> existingDetails = saleDetailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(existingDetails)) {
            saleDetailMapper.deleteBatchByIds(existingDetails.stream().map(WmsSaleDetail::getId).toList());
        }

        BigDecimal totalAmount = saveItems(sale.getId(), dto.getItems());
        
        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            sale.setTotalAmount(totalAmount);
            saleMapper.update(sale);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsSaleDetail::getSaleId).eq(id);
        List<WmsSaleDetail> details = saleDetailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(details)) {
            saleDetailMapper.deleteBatchByIds(details.stream().map(WmsSaleDetail::getId).toList());
        }

        saleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        WmsSale sale = saleMapper.selectOneById(id);
        if (sale == null) {
            throw new RuntimeException("销售单不存在");
        }

        sale.setStatus(1);
        sale.setApproveTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                sale.setApproveUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        sale.setUpdateTime(LocalDateTime.now());
        saleMapper.update(sale);

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsSaleDetail::getSaleId).eq(id);
        List<WmsSaleDetail> details = saleDetailMapper.selectListByQuery(detailQw);
        
        for (WmsSaleDetail detail : details) {
            lockStock(detail.getProductId(), detail.getWarehouseId(), detail.getQuantity(), sale.getOrderNo());
        }
    }

    private void lockStock(Long productId, Long warehouseId, BigDecimal quantity, String orderNo) {
        QueryWrapper stockQw = QueryWrapper.create()
                .where(WmsStock::getProductId).eq(productId)
                .and(WmsStock::getWarehouseId).eq(warehouseId);
        WmsStock stock = stockMapper.selectOneByQuery(stockQw);

        if (stock == null) {
            throw new RuntimeException("库存不足，商品ID: " + productId + "，仓库ID: " + warehouseId);
        }

        BigDecimal availableQty = stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : BigDecimal.ZERO;
        BigDecimal lockQty = quantity != null ? quantity : BigDecimal.ZERO;
        
        if (availableQty.compareTo(lockQty) < 0) {
            throw ExceptionUtil.bizException("可用库存不足，商品ID: " + productId + "，当前可用库存: " + availableQty + "，需要锁定: " + lockQty);
        }

        BigDecimal newAvailable = availableQty.subtract(lockQty);
        BigDecimal newLocked = (stock.getLockedQuantity() != null ? stock.getLockedQuantity() : BigDecimal.ZERO).add(lockQty);
        
        stock.setAvailableQuantity(newAvailable);
        stock.setLockedQuantity(newLocked);
        stock.setUpdateTime(LocalDateTime.now());
        stockMapper.update(stock);

        stockAlertService.checkStockAlert(productId, warehouseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long id) {
        WmsSale sale = saleMapper.selectOneById(id);
        if (sale == null) {
            throw new RuntimeException("销售单不存在");
        }

        if (sale.getStatus() != 1) {
            throw new RuntimeException("只有已审核的销售单才能出库");
        }

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsSaleDetail::getSaleId).eq(id);
        List<WmsSaleDetail> details = saleDetailMapper.selectListByQuery(detailQw);
        
        for (WmsSaleDetail detail : details) {
            decreaseStock(detail.getProductId(), detail.getWarehouseId(), detail.getQuantity(), sale.getOrderNo());
        }

        sale.setStatus(2);
        sale.setUpdateTime(LocalDateTime.now());
        saleMapper.update(sale);
    }

    private void decreaseStock(Long productId, Long warehouseId, BigDecimal quantity, String orderNo) {
        QueryWrapper stockQw = QueryWrapper.create()
                .where(WmsStock::getProductId).eq(productId)
                .and(WmsStock::getWarehouseId).eq(warehouseId);
        WmsStock stock = stockMapper.selectOneByQuery(stockQw);

        if (stock == null) {
            throw new RuntimeException("库存记录不存在，商品ID: " + productId + "，仓库ID: " + warehouseId);
        }

        BigDecimal currentQuantity = stock.getQuantity() != null ? stock.getQuantity() : BigDecimal.ZERO;
        BigDecimal currentLocked = stock.getLockedQuantity() != null ? stock.getLockedQuantity() : BigDecimal.ZERO;
        BigDecimal decreaseQty = quantity != null ? quantity : BigDecimal.ZERO;
        
        if (currentQuantity.compareTo(decreaseQty) < 0) {
            throw new RuntimeException("库存不足，商品ID: " + productId + "，当前库存: " + currentQuantity + "，需要出库: " + decreaseQty);
        }

        BigDecimal beforeQuantity = currentQuantity;
        BigDecimal afterQuantity = currentQuantity.subtract(decreaseQty);
        
        stock.setQuantity(afterQuantity);
        stock.setLockedQuantity(currentLocked.subtract(decreaseQty));
        stock.setUpdateTime(LocalDateTime.now());
        stockMapper.update(stock);

        WmsStockRecord record = new WmsStockRecord();
        record.setProductId(productId);
        record.setWarehouseId(warehouseId);
        record.setOrderType("sale");
        record.setOrderNo(orderNo);
        record.setRecordType(2);
        record.setQuantity(decreaseQty.negate());
        record.setBeforeQuantity(beforeQuantity);
        record.setAfterQuantity(afterQuantity);
        record.setCreateTime(LocalDateTime.now());
        
        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                record.setOperator(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }
        
        stockRecordMapper.insert(record);

        stockAlertService.checkStockAlert(productId, warehouseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        WmsSale sale = saleMapper.selectOneById(id);
        if (sale == null) {
            throw new RuntimeException("销售单不存在");
        }

        if (sale.getStatus() == 1) {
            QueryWrapper detailQw = QueryWrapper.create()
                    .where(WmsSaleDetail::getSaleId).eq(id);
            List<WmsSaleDetail> details = saleDetailMapper.selectListByQuery(detailQw);
            
            for (WmsSaleDetail detail : details) {
                unlockStock(detail.getProductId(), detail.getWarehouseId(), detail.getQuantity());
            }
        }

        sale.setStatus(3);
        sale.setUpdateTime(LocalDateTime.now());
        saleMapper.update(sale);
    }

    private void unlockStock(Long productId, Long warehouseId, BigDecimal quantity) {
        QueryWrapper stockQw = QueryWrapper.create()
                .where(WmsStock::getProductId).eq(productId)
                .and(WmsStock::getWarehouseId).eq(warehouseId);
        WmsStock stock = stockMapper.selectOneByQuery(stockQw);

        if (stock == null) {
            return;
        }

        BigDecimal unlockQty = quantity != null ? quantity : BigDecimal.ZERO;
        BigDecimal currentLocked = stock.getLockedQuantity() != null ? stock.getLockedQuantity() : BigDecimal.ZERO;
        BigDecimal currentAvailable = stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : BigDecimal.ZERO;
        
        stock.setLockedQuantity(currentLocked.subtract(unlockQty));
        stock.setAvailableQuantity(currentAvailable.add(unlockQty));
        stock.setUpdateTime(LocalDateTime.now());
        stockMapper.update(stock);
    }

    private BigDecimal saveItems(Long saleId, List<WmsSaleItemDTO> items) {
        if (CollectionUtils.isEmpty(items)) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (WmsSaleItemDTO item : items) {
            WmsSaleDetail detail = new WmsSaleDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setSaleId(saleId);
            
            BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            BigDecimal amount = quantity.multiply(price);
            detail.setAmount(amount);
            totalAmount = totalAmount.add(amount);
            
            if (detail.getShippedQuantity() == null) {
                detail.setShippedQuantity(BigDecimal.ZERO);
            }
            if (detail.getTaxRate() == null) {
                detail.setTaxRate(BigDecimal.ZERO);
            }
            if (detail.getTaxAmount() == null) {
                detail.setTaxAmount(BigDecimal.ZERO);
            }
            
            saleDetailMapper.insert(detail);
        }
        return totalAmount;
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        return "SO" + date + seq;
    }
}
