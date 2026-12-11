package org.clean.wms.transfer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.clean.wms.stock.service.WmsStockService;
import org.clean.wms.transfer.dto.WmsStockTransferItemDTO;
import org.clean.wms.transfer.dto.WmsStockTransferSaveDTO;
import org.clean.wms.transfer.entity.WmsStockTransfer;
import org.clean.wms.transfer.entity.WmsStockTransferDetail;
import org.clean.wms.transfer.mapper.WmsStockTransferDetailMapper;
import org.clean.wms.transfer.mapper.WmsStockTransferMapper;
import org.clean.wms.transfer.query.WmsStockTransferQuery;
import org.clean.wms.transfer.service.WmsStockTransferService;
import org.clean.wms.transfer.vo.WmsStockTransferDetailVO;
import org.clean.wms.transfer.vo.WmsStockTransferVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.clean.wms.transfer.entity.table.WmsStockTransferTableDef.WMS_STOCK_TRANSFER;
import static org.clean.wms.stock.entity.table.WmsStockTableDef.WMS_STOCK;
import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;

@Service
@RequiredArgsConstructor
public class WmsStockTransferServiceImpl implements WmsStockTransferService {

    private final WmsStockTransferMapper transferMapper;
    private final WmsStockTransferDetailMapper detailMapper;
    private final WmsStockService stockService;
    private final WmsProductMapper productMapper;
    private final WmsStockMapper stockMapper;

    @Override
    public Page<WmsStockTransfer> page(Page<WmsStockTransfer> page, WmsStockTransferQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_TRANSFER)
                .where(WMS_STOCK_TRANSFER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getTransferNo())) {
            qw.and(WMS_STOCK_TRANSFER.TRANSFER_NO.like(query.getTransferNo()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_STOCK_TRANSFER.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_STOCK_TRANSFER.CREATE_TIME.desc());
        return transferMapper.paginate(page, qw);
    }

    @Override
    public WmsStockTransferVO getDetailById(Serializable id) {
        WmsStockTransfer transfer = transferMapper.selectOneById(id);
        if (transfer == null) {
            return null;
        }

        WmsStockTransferVO vo = new WmsStockTransferVO();
        BeanUtil.copyProperties(transfer, vo);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsStockTransferDetail.class)
                .where(WmsStockTransferDetail::getTransferId).eq(id);
        List<WmsStockTransferDetail> details = detailMapper.selectListByQuery(qw);
        
        List<WmsStockTransferDetailVO> detailVOs = new ArrayList<>();
        for (WmsStockTransferDetail detail : details) {
            WmsStockTransferDetailVO detailVO = new WmsStockTransferDetailVO();
            detailVO.setId(detail.getId());
            detailVO.setProductId(detail.getProductId());
            detailVO.setQuantity(detail.getQuantity());
            detailVO.setRemark(detail.getRemark());
            
            WmsProduct product = productMapper.selectOneById(detail.getProductId());
            if (product != null) {
                detailVO.setProductName(product.getName());
                detailVO.setProductCode(product.getCode());
            }
            
            QueryWrapper stockQw = QueryWrapper.create()
                    .select(WMS_STOCK.AVAILABLE_QUANTITY)
                    .from(WMS_STOCK)
                    .where(WMS_STOCK.PRODUCT_ID.eq(detail.getProductId()))
                    .and(WMS_STOCK.WAREHOUSE_ID.eq(transfer.getFromWarehouseId()));
            WmsStock stock = stockMapper.selectOneByQuery(stockQw);
            if (stock != null) {
                detailVO.setAvailableQuantity(stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : BigDecimal.ZERO);
            } else {
                detailVO.setAvailableQuantity(BigDecimal.ZERO);
            }
            
            detailVOs.add(detailVO);
        }
        vo.setDetails(detailVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsStockTransferSaveDTO dto) {
        WmsStockTransfer transfer = new WmsStockTransfer();
        BeanUtil.copyProperties(dto, transfer);

        transfer.setTransferNo(generateTransferNo());
        transfer.setStatus(0);
        transfer.setCreateTime(LocalDateTime.now());

        transferMapper.insert(transfer);

        saveDetails(transfer.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsStockTransferSaveDTO dto) {
        WmsStockTransfer transfer = transferMapper.selectOneById(dto.getId());
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }

        BeanUtil.copyProperties(dto, transfer);
        transfer.setUpdateTime(LocalDateTime.now());
        transferMapper.update(transfer);

        QueryWrapper deleteQw = QueryWrapper.create()
                .where(WmsStockTransferDetail::getTransferId).eq(dto.getId());
        detailMapper.deleteByQuery(deleteQw);

        saveDetails(dto.getId(), dto.getItems());
    }

    private void saveDetails(Long transferId, List<WmsStockTransferItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }

        for (WmsStockTransferItemDTO item : items) {
            WmsStockTransferDetail detail = new WmsStockTransferDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setTransferId(transferId);
            detailMapper.insert(detail);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Serializable id) {
        WmsStockTransfer transfer = transferMapper.selectOneById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }

        transfer.setStatus(1);
        transfer.setUpdateTime(LocalDateTime.now());
        transferMapper.update(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Serializable id) {
        WmsStockTransfer transfer = transferMapper.selectOneById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }

        transfer.setStatus(2);
        transfer.setApproveTime(LocalDateTime.now());
        transfer.setUpdateTime(LocalDateTime.now());
        transferMapper.update(transfer);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsStockTransferDetail.class)
                .where(WmsStockTransferDetail::getTransferId).eq(id);
        List<WmsStockTransferDetail> details = detailMapper.selectListByQuery(qw);

        for (WmsStockTransferDetail detail : details) {
            stockService.transferStock(
                detail.getProductId(),
                transfer.getFromWarehouseId(),
                transfer.getToWarehouseId(),
                detail.getQuantity()
            );
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Serializable id) {
        WmsStockTransfer transfer = transferMapper.selectOneById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }

        transfer.setStatus(3);
        transfer.setUpdateTime(LocalDateTime.now());
        transferMapper.update(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        WmsStockTransfer transfer = transferMapper.selectOneById(id);
        if (transfer != null && transfer.getStatus() > 0) {
            throw new RuntimeException("已提交的调拨单不能删除");
        }

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsStockTransferDetail.class)
                .where(WmsStockTransferDetail::getTransferId).eq(id);
        detailMapper.deleteByQuery(qw);

        transferMapper.deleteById(id);
    }

    private String generateTransferNo() {
        return "TR" + System.currentTimeMillis();
    }
}
