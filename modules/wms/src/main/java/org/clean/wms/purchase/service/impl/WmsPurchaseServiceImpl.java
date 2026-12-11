package org.clean.wms.purchase.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.purchase.dto.WmsPurchaseItemDTO;
import org.clean.wms.purchase.dto.WmsPurchaseSaveDTO;
import org.clean.wms.purchase.entity.WmsPurchase;
import org.clean.wms.purchase.entity.WmsPurchaseDetail;
import org.clean.wms.purchase.mapper.WmsPurchaseDetailMapper;
import org.clean.wms.purchase.mapper.WmsPurchaseMapper;
import org.clean.wms.purchase.query.WmsPurchaseQuery;
import org.clean.wms.purchase.service.WmsPurchaseService;
import org.clean.wms.purchase.vo.WmsPurchaseDetailVO;
import org.clean.wms.purchase.vo.WmsPurchaseVO;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.stock.mapper.WmsStockRecordMapper;
import org.clean.wms.supplier.entity.WmsSupplier;
import org.clean.wms.supplier.mapper.WmsSupplierMapper;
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

import static org.clean.wms.purchase.entity.table.WmsPurchaseTableDef.WMS_PURCHASE;
import static org.clean.wms.purchase.entity.table.WmsPurchaseDetailTableDef.WMS_PURCHASE_DETAIL;
import static org.clean.wms.supplier.entity.table.WmsSupplierTableDef.WMS_SUPPLIER;
import static org.clean.wms.warehouse.entity.table.WmsWarehouseTableDef.WMS_WAREHOUSE;
import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.product.entity.table.WmsUnitTableDef.WMS_UNIT;
import static org.clean.wms.product.entity.table.WmsCategoryTableDef.WMS_CATEGORY;

@Service
@RequiredArgsConstructor
public class WmsPurchaseServiceImpl implements WmsPurchaseService {

    private final WmsPurchaseMapper purchaseMapper;
    private final WmsPurchaseDetailMapper purchaseDetailMapper;
    private final WmsSupplierMapper supplierMapper;
    private final WmsWarehouseMapper warehouseMapper;
    private final WmsProductMapper productMapper;
    private final WmsStockMapper stockMapper;
    private final WmsStockRecordMapper stockRecordMapper;
    private final WmsStockAlertService stockAlertService;

    @Override
    public Page<WmsPurchaseVO> page(Page<WmsPurchaseVO> page, WmsPurchaseQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_PURCHASE.ALL_COLUMNS,
                        WMS_SUPPLIER.NAME.as("supplierName"),
                        WMS_WAREHOUSE.NAME.as("warehouseName")
                )
                .from(WMS_PURCHASE)
                .leftJoin(WMS_SUPPLIER).on(WMS_PURCHASE.SUPPLIER_ID.eq(WMS_SUPPLIER.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_PURCHASE.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .where(WMS_PURCHASE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_PURCHASE.ORDER_NO.like(query.getOrderNo()));
        }
        if (query.getSupplierId() != null) {
            qw.and(WMS_PURCHASE.SUPPLIER_ID.eq(query.getSupplierId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_PURCHASE.STATUS.eq(query.getStatus()));
        }
        if (StrUtil.isNotBlank(query.getOrderDateStart())) {
            qw.and(WMS_PURCHASE.ORDER_DATE.ge(query.getOrderDateStart()));
        }
        if (StrUtil.isNotBlank(query.getOrderDateEnd())) {
            qw.and(WMS_PURCHASE.ORDER_DATE.le(query.getOrderDateEnd()));
        }

        qw.orderBy(WMS_PURCHASE.CREATE_TIME.desc());

        return purchaseMapper.paginateAs(page.getPageNumber(), page.getPageSize(), qw, WmsPurchaseVO.class);
    }

    @Override
    public List<WmsPurchase> list(WmsPurchaseQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_PURCHASE)
                .where(WMS_PURCHASE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_PURCHASE.ORDER_NO.like(query.getOrderNo()));
        }
        if (query.getSupplierId() != null) {
            qw.and(WMS_PURCHASE.SUPPLIER_ID.eq(query.getSupplierId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_PURCHASE.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_PURCHASE.CREATE_TIME.desc());
        return purchaseMapper.selectListByQuery(qw);
    }

    @Override
    public WmsPurchaseVO getDetailById(Serializable id) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_PURCHASE.ALL_COLUMNS,
                        WMS_SUPPLIER.NAME.as("supplierName"),
                        WMS_WAREHOUSE.NAME.as("warehouseName")
                )
                .from(WMS_PURCHASE)
                .leftJoin(WMS_SUPPLIER).on(WMS_PURCHASE.SUPPLIER_ID.eq(WMS_SUPPLIER.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_PURCHASE.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .where(WMS_PURCHASE.ID.eq(id));

        WmsPurchaseVO vo = purchaseMapper.selectOneByQueryAs(qw, WmsPurchaseVO.class);
        if (vo == null) {
            return null;
        }

        QueryWrapper detailQw = QueryWrapper.create()
                .select(
                        WMS_PURCHASE_DETAIL.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.CODE.as("productCode"),
                        WMS_PRODUCT.SPEC.as("spec"),
                        WMS_WAREHOUSE.NAME.as("warehouseName"),
                        WMS_UNIT.NAME.as("unit"),
                        WMS_CATEGORY.NAME.as("categoryName")
                )
                .from(WMS_PURCHASE_DETAIL)
                .leftJoin(WMS_PRODUCT).on(WMS_PURCHASE_DETAIL.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_PURCHASE_DETAIL.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .leftJoin(WMS_UNIT).on(WMS_PURCHASE_DETAIL.UNIT_ID.eq(WMS_UNIT.ID))
                .leftJoin(WMS_CATEGORY).on(WMS_PRODUCT.CATEGORY_ID.eq(WMS_CATEGORY.ID))
                .where(WMS_PURCHASE_DETAIL.PURCHASE_ID.eq(id));

        List<WmsPurchaseDetailVO> itemVOs = purchaseDetailMapper.selectListByQueryAs(detailQw, WmsPurchaseDetailVO.class);
        
        for (WmsPurchaseDetailVO detailVO : itemVOs) {
            BigDecimal subtotal = (detailVO.getQuantity() != null ? detailVO.getQuantity() : BigDecimal.ZERO)
                    .multiply(detailVO.getPrice() != null ? detailVO.getPrice() : BigDecimal.ZERO);
            detailVO.setSubtotal(subtotal);
        }
        
        vo.setItems(itemVOs);
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsPurchaseSaveDTO dto) {
        WmsPurchase purchase = new WmsPurchase();
        BeanUtil.copyProperties(dto, purchase);

        purchase.setOrderNo(generateOrderNo());
        purchase.setStatus(0);
        purchase.setOrderDate(dto.getOrderDate() != null ? dto.getOrderDate() : LocalDate.now());
        purchase.setCreateTime(LocalDateTime.now());

        if (dto.getTotalAmount() == null && !CollectionUtils.isEmpty(dto.getItems())) {
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (WmsPurchaseItemDTO item : dto.getItems()) {
                BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
                BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                totalAmount = totalAmount.add(quantity.multiply(price));
            }
            purchase.setTotalAmount(totalAmount);
        } else if (dto.getTotalAmount() != null) {
            purchase.setTotalAmount(dto.getTotalAmount());
        } else {
            purchase.setTotalAmount(BigDecimal.ZERO);
        }

        purchase.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        purchase.setPaidAmount(dto.getPaidAmount() != null ? dto.getPaidAmount() : BigDecimal.ZERO);

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                purchase.setCreateUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        purchaseMapper.insert(purchase);
        saveItems(purchase.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsPurchaseSaveDTO dto) {
        WmsPurchase purchase = purchaseMapper.selectOneById(dto.getId());
        if (purchase == null) {
            throw new RuntimeException("采购单不存在");
        }

        BeanUtil.copyProperties(dto, purchase);
        purchase.setUpdateTime(LocalDateTime.now());

        if (dto.getTotalAmount() == null && !CollectionUtils.isEmpty(dto.getItems())) {
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (WmsPurchaseItemDTO item : dto.getItems()) {
                BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
                BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                totalAmount = totalAmount.add(quantity.multiply(price));
            }
            purchase.setTotalAmount(totalAmount);
        } else if (dto.getTotalAmount() != null) {
            purchase.setTotalAmount(dto.getTotalAmount());
        }

        purchaseMapper.update(purchase);

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsPurchaseDetail::getPurchaseId).eq(purchase.getId());
        List<WmsPurchaseDetail> existingDetails = purchaseDetailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(existingDetails)) {
            purchaseDetailMapper.deleteBatchByIds(existingDetails.stream().map(WmsPurchaseDetail::getId).toList());
        }

        saveItems(purchase.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsPurchaseDetail::getPurchaseId).eq(id);
        List<WmsPurchaseDetail> details = purchaseDetailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(details)) {
            purchaseDetailMapper.deleteBatchByIds(details.stream().map(WmsPurchaseDetail::getId).toList());
        }

        purchaseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        WmsPurchase purchase = purchaseMapper.selectOneById(id);
        if (purchase == null) {
            throw new RuntimeException("采购单不存在");
        }

        purchase.setStatus(1);
        purchase.setApproveTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                purchase.setApproveUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        purchase.setUpdateTime(LocalDateTime.now());
        purchaseMapper.update(purchase);
    }

    private void increaseStock(Long productId, Long warehouseId, BigDecimal quantity, 
                               BigDecimal price, String orderNo) {
        QueryWrapper stockQw = QueryWrapper.create()
                .where(WmsStock::getProductId).eq(productId)
                .and(WmsStock::getWarehouseId).eq(warehouseId);
        WmsStock stock = stockMapper.selectOneByQuery(stockQw);

        BigDecimal beforeQuantity = BigDecimal.ZERO;
        BigDecimal afterQuantity = BigDecimal.ZERO;
        BigDecimal addQuantity = quantity != null ? quantity : BigDecimal.ZERO;

        if (stock == null) {
            stock = new WmsStock();
            stock.setProductId(productId);
            stock.setWarehouseId(warehouseId);
            stock.setQuantity(addQuantity);
            stock.setAvailableQuantity(addQuantity);
            stock.setLockedQuantity(BigDecimal.ZERO);
            stock.setCostPrice(price != null ? price : BigDecimal.ZERO);
            stock.setCreateTime(LocalDateTime.now());
            stockMapper.insert(stock);
            afterQuantity = addQuantity;
        } else {
            beforeQuantity = stock.getQuantity() != null ? stock.getQuantity() : BigDecimal.ZERO;
            BigDecimal newQuantity = beforeQuantity.add(addQuantity);
            BigDecimal newAvailable = (stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : BigDecimal.ZERO).add(addQuantity);
            stock.setQuantity(newQuantity);
            stock.setAvailableQuantity(newAvailable);
            if (price != null) {
                stock.setCostPrice(price);
            }
            stock.setUpdateTime(LocalDateTime.now());
            stockMapper.update(stock);
            afterQuantity = newQuantity;
        }

        WmsStockRecord record = new WmsStockRecord();
        record.setProductId(productId);
        record.setWarehouseId(warehouseId);
        record.setOrderType("purchase");
        record.setOrderNo(orderNo);
        record.setRecordType(1);
        record.setQuantity(addQuantity);
        record.setBeforeQuantity(beforeQuantity);
        record.setAfterQuantity(afterQuantity);
        record.setPrice(price);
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
    public void receive(Long id) {
        WmsPurchase purchase = purchaseMapper.selectOneById(id);
        if (purchase == null) {
            throw new RuntimeException("采购单不存在");
        }

        if (purchase.getStatus() != 1) {
            throw new RuntimeException("只有已审核的采购单才能入库");
        }

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsPurchaseDetail::getPurchaseId).eq(id);
        List<WmsPurchaseDetail> details = purchaseDetailMapper.selectListByQuery(detailQw);
        
        for (WmsPurchaseDetail detail : details) {
            increaseStock(detail.getProductId(), detail.getWarehouseId(), detail.getQuantity(), 
                    detail.getPrice(), purchase.getOrderNo());
        }

        purchase.setStatus(2);
        purchase.setUpdateTime(LocalDateTime.now());
        purchaseMapper.update(purchase);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        WmsPurchase purchase = purchaseMapper.selectOneById(id);
        if (purchase == null) {
            throw new RuntimeException("采购单不存在");
        }

        purchase.setStatus(3);
        purchase.setUpdateTime(LocalDateTime.now());
        purchaseMapper.update(purchase);
    }

    private void saveItems(Long purchaseId, List<WmsPurchaseItemDTO> items) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (WmsPurchaseItemDTO item : items) {
            WmsPurchaseDetail detail = new WmsPurchaseDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setPurchaseId(purchaseId);
            
            BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            BigDecimal amount = quantity.multiply(price);
            detail.setAmount(amount);
            
            if (detail.getReceivedQuantity() == null) {
                detail.setReceivedQuantity(BigDecimal.ZERO);
            }
            if (detail.getTaxRate() == null) {
                detail.setTaxRate(BigDecimal.ZERO);
            }
            if (detail.getTaxAmount() == null) {
                detail.setTaxAmount(BigDecimal.ZERO);
            }
            
            purchaseDetailMapper.insert(detail);
        }
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        return "PO" + date + seq;
    }
}
