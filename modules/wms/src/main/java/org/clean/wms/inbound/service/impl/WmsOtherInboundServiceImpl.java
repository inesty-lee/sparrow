package org.clean.wms.inbound.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.inbound.dto.WmsOtherInboundItemDTO;
import org.clean.wms.inbound.dto.WmsOtherInboundSaveDTO;
import org.clean.wms.inbound.entity.WmsOtherInbound;
import org.clean.wms.inbound.entity.WmsOtherInboundDetail;
import org.clean.wms.inbound.mapper.WmsOtherInboundDetailMapper;
import org.clean.wms.inbound.mapper.WmsOtherInboundMapper;
import org.clean.wms.inbound.query.WmsOtherInboundQuery;
import org.clean.wms.inbound.service.WmsOtherInboundService;
import org.clean.wms.inbound.vo.WmsOtherInboundVO;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.service.WmsStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.inbound.entity.table.WmsOtherInboundTableDef.WMS_OTHER_INBOUND;

@Service
@RequiredArgsConstructor
public class WmsOtherInboundServiceImpl implements WmsOtherInboundService {

    private final WmsOtherInboundMapper inboundMapper;
    private final WmsOtherInboundDetailMapper detailMapper;
    private final WmsStockService stockService;

    @Override
    public Page<WmsOtherInbound> page(Page<WmsOtherInbound> page, WmsOtherInboundQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_OTHER_INBOUND)
                .where(WMS_OTHER_INBOUND.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_OTHER_INBOUND.ORDER_NO.like(query.getOrderNo()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_OTHER_INBOUND.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getInboundType() != null) {
            qw.and(WMS_OTHER_INBOUND.INBOUND_TYPE.eq(query.getInboundType()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_OTHER_INBOUND.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_OTHER_INBOUND.CREATE_TIME.desc());
        return inboundMapper.paginate(page, qw);
    }

    @Override
    public WmsOtherInboundVO getDetailById(Serializable id) {
        WmsOtherInbound inbound = inboundMapper.selectOneById(id);
        if (inbound == null) {
            return null;
        }

        WmsOtherInboundVO vo = new WmsOtherInboundVO();
        BeanUtil.copyProperties(inbound, vo);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherInboundDetail.class)
                .where(WmsOtherInboundDetail::getInboundId).eq(id);
        List<WmsOtherInboundDetail> details = detailMapper.selectListByQuery(qw);
        vo.setDetails(details);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsOtherInboundSaveDTO dto) {
        WmsOtherInbound inbound = new WmsOtherInbound();
        BeanUtil.copyProperties(dto, inbound);

        inbound.setOrderNo(generateOrderNo());
        inbound.setStatus(0);
        inbound.setTotalAmount(BigDecimal.ZERO);
        inbound.setCreateTime(LocalDateTime.now());

        inboundMapper.insert(inbound);

        BigDecimal totalAmount = saveDetails(inbound.getId(), dto.getItems());
        
        inbound.setTotalAmount(totalAmount);
        inboundMapper.update(inbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsOtherInboundSaveDTO dto) {
        WmsOtherInbound inbound = inboundMapper.selectOneById(dto.getId());
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }

        BeanUtil.copyProperties(dto, inbound);
        inbound.setUpdateTime(LocalDateTime.now());
        inboundMapper.update(inbound);

        QueryWrapper deleteQw = QueryWrapper.create()
                .where(WmsOtherInboundDetail::getInboundId).eq(dto.getId());
        detailMapper.deleteByQuery(deleteQw);

        saveDetails(dto.getId(), dto.getItems());
    }

    private BigDecimal saveDetails(Long inboundId, List<WmsOtherInboundItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (WmsOtherInboundItemDTO item : items) {
            WmsOtherInboundDetail detail = new WmsOtherInboundDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setInboundId(inboundId);

            BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            BigDecimal amount = quantity.multiply(price);
            detail.setAmount(amount);

            totalAmount = totalAmount.add(amount);
            detailMapper.insert(detail);
        }

        return totalAmount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Serializable id) {
        WmsOtherInbound inbound = inboundMapper.selectOneById(id);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }

        inbound.setStatus(1);
        inbound.setUpdateTime(LocalDateTime.now());
        inboundMapper.update(inbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Serializable id) {
        WmsOtherInbound inbound = inboundMapper.selectOneById(id);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }

        inbound.setStatus(2);
        inbound.setApproveTime(LocalDateTime.now());
        inbound.setUpdateTime(LocalDateTime.now());
        inboundMapper.update(inbound);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherInboundDetail.class)
                .where(WmsOtherInboundDetail::getInboundId).eq(id);
        List<WmsOtherInboundDetail> details = detailMapper.selectListByQuery(qw);

        for (WmsOtherInboundDetail detail : details) {
            WmsStockAdjustDTO adjustDTO = new WmsStockAdjustDTO();
            adjustDTO.setProductId(detail.getProductId());
            adjustDTO.setWarehouseId(inbound.getWarehouseId());
            adjustDTO.setQuantity(detail.getQuantity());
            adjustDTO.setPrice(detail.getPrice());
            adjustDTO.setRecordType(1);
            adjustDTO.setOrderType("other_inbound");
            adjustDTO.setOrderNo(inbound.getOrderNo());
            stockService.adjust(adjustDTO);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        WmsOtherInbound inbound = inboundMapper.selectOneById(id);
        if (inbound != null && inbound.getStatus() > 0) {
            throw new RuntimeException("已提交的入库单不能删除");
        }

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherInboundDetail.class)
                .where(WmsOtherInboundDetail::getInboundId).eq(id);
        detailMapper.deleteByQuery(qw);

        inboundMapper.deleteById(id);
    }

    private String generateOrderNo() {
        return "OI" + System.currentTimeMillis();
    }
}
