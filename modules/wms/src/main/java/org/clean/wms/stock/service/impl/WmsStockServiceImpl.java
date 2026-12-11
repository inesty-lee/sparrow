package org.clean.wms.stock.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.stock.mapper.WmsStockRecordMapper;
import org.clean.wms.stock.query.WmsStockQuery;
import org.clean.wms.stock.service.WmsStockService;
import org.clean.wms.stock.vo.WmsStockVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.stock.entity.table.WmsStockRecordTableDef.WMS_STOCK_RECORD;
import static org.clean.wms.stock.entity.table.WmsStockTableDef.WMS_STOCK;
import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.warehouse.entity.table.WmsWarehouseTableDef.WMS_WAREHOUSE;
import static org.clean.wms.product.entity.table.WmsUnitTableDef.WMS_UNIT;
import static org.clean.wms.product.entity.table.WmsCategoryTableDef.WMS_CATEGORY;

@Service
@RequiredArgsConstructor
public class WmsStockServiceImpl implements WmsStockService {

    private final WmsStockMapper stockMapper;
    private final WmsStockRecordMapper stockRecordMapper;
    private final WmsStockAlertService stockAlertService;

    @Override
    public Page<WmsStockVO> page(Page<WmsStockVO> page, WmsStockQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_STOCK.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.CODE.as("productCode"),
                        WMS_PRODUCT.SPEC.as("spec"),
                        WMS_PRODUCT.UNIT_ID.as("unitId"),
                        WMS_WAREHOUSE.NAME.as("warehouseName"),
                        WMS_UNIT.NAME.as("unitName"),
                        WMS_CATEGORY.NAME.as("categoryName")
                )
                .from(WMS_STOCK)
                .leftJoin(WMS_PRODUCT).on(WMS_STOCK.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_STOCK.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .leftJoin(WMS_UNIT).on(WMS_PRODUCT.UNIT_ID.eq(WMS_UNIT.ID))
                .leftJoin(WMS_CATEGORY).on(WMS_PRODUCT.CATEGORY_ID.eq(WMS_CATEGORY.ID))
                .where(WMS_STOCK.ID.isNotNull());

        if (query.getProductId() != null) {
            qw.and(WMS_STOCK.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (StrUtil.isNotBlank(query.getKeyword())) {
            qw.and(WMS_PRODUCT.NAME.like(query.getKeyword())
                    .or(WMS_PRODUCT.CODE.like(query.getKeyword())));
        }

        qw.orderBy(WMS_STOCK.UPDATE_TIME.desc());

        return stockMapper.paginateAs(page.getPageNumber(), page.getPageSize(), qw, WmsStockVO.class);
    }

    @Override
    public List<WmsStockVO> list(WmsStockQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_STOCK.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.CODE.as("productCode"),
                        WMS_PRODUCT.SPEC.as("spec"),
                        WMS_PRODUCT.UNIT_ID.as("unitId"),
                        WMS_WAREHOUSE.NAME.as("warehouseName"),
                        WMS_UNIT.NAME.as("unitName"),
                        WMS_CATEGORY.NAME.as("categoryName")
                )
                .from(WMS_STOCK)
                .leftJoin(WMS_PRODUCT).on(WMS_STOCK.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .leftJoin(WMS_WAREHOUSE).on(WMS_STOCK.WAREHOUSE_ID.eq(WMS_WAREHOUSE.ID))
                .leftJoin(WMS_UNIT).on(WMS_PRODUCT.UNIT_ID.eq(WMS_UNIT.ID))
                .leftJoin(WMS_CATEGORY).on(WMS_PRODUCT.CATEGORY_ID.eq(WMS_CATEGORY.ID))
                .where(WMS_STOCK.ID.isNotNull());

        if (query.getProductId() != null) {
            qw.and(WMS_STOCK.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (StrUtil.isNotBlank(query.getKeyword())) {
            qw.and(WMS_PRODUCT.NAME.like(query.getKeyword())
                    .or(WMS_PRODUCT.CODE.like(query.getKeyword())));
        }

        qw.orderBy(WMS_STOCK.UPDATE_TIME.desc());
        return stockMapper.selectListByQueryAs(qw, WmsStockVO.class);
    }

    @Override
    public WmsStock getById(Serializable id) {
        return stockMapper.selectOneById(id);
    }

    @Override
    public Page<WmsStockRecord> recordPage(Page<WmsStockRecord> page, WmsStockQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_RECORD)
                .where(WMS_STOCK_RECORD.ID.isNotNull());

        if (query.getProductId() != null) {
            qw.and(WMS_STOCK_RECORD.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK_RECORD.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }

        qw.orderBy(WMS_STOCK_RECORD.CREATE_TIME.desc());
        return stockRecordMapper.paginate(page, qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(WmsStockAdjustDTO dto) {
        WmsStock stock = getByProductAndWarehouse(dto.getProductId(), dto.getWarehouseId());

        BigDecimal beforeQuantity = BigDecimal.ZERO;

        if (stock == null) {
            stock = new WmsStock();
            stock.setProductId(dto.getProductId());
            stock.setWarehouseId(dto.getWarehouseId());
            stock.setQuantity(BigDecimal.ZERO);
            stock.setAvailableQuantity(BigDecimal.ZERO);
            stock.setLockedQuantity(BigDecimal.ZERO);
            stock.setCostPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
            stock.setCreateTime(LocalDateTime.now());
            stockMapper.insert(stock);
        } else {
            beforeQuantity = stock.getQuantity();
        }

        BigDecimal adjustQuantity = dto.getQuantity();
        if (adjustQuantity == null) {
            adjustQuantity = BigDecimal.ZERO;
        }

        if (dto.getRecordType() == 1 || (dto.getRecordType() == 3 && adjustQuantity.compareTo(BigDecimal.ZERO) > 0)) {
            stock.setQuantity(stock.getQuantity().add(adjustQuantity));
            stock.setAvailableQuantity(stock.getAvailableQuantity().add(adjustQuantity));
            if (dto.getPrice() != null) {
                stock.setCostPrice(dto.getPrice());
            }
        } else if (dto.getRecordType() == 2 || (dto.getRecordType() == 3 && adjustQuantity.compareTo(BigDecimal.ZERO) < 0)) {
            stock.setQuantity(stock.getQuantity().add(adjustQuantity));
            stock.setAvailableQuantity(stock.getAvailableQuantity().add(adjustQuantity));
        }

        stock.setUpdateTime(LocalDateTime.now());
        stockMapper.update(stock);

        WmsStockRecord record = new WmsStockRecord();
        record.setProductId(dto.getProductId());
        record.setWarehouseId(dto.getWarehouseId());
        record.setOrderType(dto.getOrderType() != null ? dto.getOrderType() : "adjust");
        record.setOrderNo(dto.getOrderNo() != null ? dto.getOrderNo() : "ADJ" + System.currentTimeMillis());
        record.setRecordType(dto.getRecordType() != null ? dto.getRecordType() : 3);
        record.setQuantity(adjustQuantity);
        record.setBeforeQuantity(beforeQuantity);
        record.setAfterQuantity(stock.getQuantity());
        record.setPrice(dto.getPrice());
        record.setAmount(dto.getAmount());
        record.setCreateTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                record.setOperator(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        stockRecordMapper.insert(record);

        stockAlertService.checkStockAlert(dto.getProductId(), dto.getWarehouseId());
    }

    private WmsStock getByProductAndWarehouse(Long productId, Long warehouseId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_STOCK.PRODUCT_ID.eq(productId))
                .and(WMS_STOCK.WAREHOUSE_ID.eq(warehouseId));
        return stockMapper.selectOneByQuery(qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferStock(Long productId, Long fromWarehouseId, Long toWarehouseId, BigDecimal quantity) {
        WmsStock fromStock = getByProductAndWarehouse(productId, fromWarehouseId);
        if (fromStock == null) {
            throw new RuntimeException("调出仓库无此商品库存");
        }
        
        BigDecimal availableQty = fromStock.getAvailableQuantity() != null ? fromStock.getAvailableQuantity() : BigDecimal.ZERO;
        if (availableQty.compareTo(quantity) < 0) {
            throw new RuntimeException("可用库存不足，当前可用库存: " + availableQty);
        }

        WmsStockAdjustDTO outDto = new WmsStockAdjustDTO();
        outDto.setProductId(productId);
        outDto.setWarehouseId(fromWarehouseId);
        outDto.setQuantity(quantity.negate());
        outDto.setRecordType(2);
        outDto.setOrderType("transfer_out");
        outDto.setOrderNo("TR" + System.currentTimeMillis());
        adjust(outDto);

        WmsStockAdjustDTO inDto = new WmsStockAdjustDTO();
        inDto.setProductId(productId);
        inDto.setWarehouseId(toWarehouseId);
        inDto.setQuantity(quantity);
        inDto.setRecordType(1);
        inDto.setOrderType("transfer_in");
        inDto.setOrderNo("TR" + System.currentTimeMillis());
        adjust(inDto);
    }
}
