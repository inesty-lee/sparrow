package org.clean.wms.outbound.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.outbound.dto.WmsOtherOutboundItemDTO;
import org.clean.wms.outbound.dto.WmsOtherOutboundSaveDTO;
import org.clean.wms.outbound.entity.WmsOtherOutbound;
import org.clean.wms.outbound.entity.WmsOtherOutboundDetail;
import org.clean.wms.outbound.mapper.WmsOtherOutboundDetailMapper;
import org.clean.wms.outbound.mapper.WmsOtherOutboundMapper;
import org.clean.wms.outbound.query.WmsOtherOutboundQuery;
import org.clean.wms.outbound.service.WmsOtherOutboundService;
import org.clean.wms.outbound.vo.WmsOtherOutboundVO;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.service.WmsStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.outbound.entity.table.WmsOtherOutboundTableDef.WMS_OTHER_OUTBOUND;

@Service
@RequiredArgsConstructor
public class WmsOtherOutboundServiceImpl implements WmsOtherOutboundService {

    private final WmsOtherOutboundMapper outboundMapper;
    private final WmsOtherOutboundDetailMapper detailMapper;
    private final WmsStockService stockService;

    @Override
    public Page<WmsOtherOutbound> page(Page<WmsOtherOutbound> page, WmsOtherOutboundQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_OTHER_OUTBOUND)
                .where(WMS_OTHER_OUTBOUND.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getOrderNo())) {
            qw.and(WMS_OTHER_OUTBOUND.ORDER_NO.like(query.getOrderNo()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_OTHER_OUTBOUND.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getOutboundType() != null) {
            qw.and(WMS_OTHER_OUTBOUND.OUTBOUND_TYPE.eq(query.getOutboundType()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_OTHER_OUTBOUND.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_OTHER_OUTBOUND.CREATE_TIME.desc());
        return outboundMapper.paginate(page, qw);
    }

    @Override
    public WmsOtherOutboundVO getDetailById(Serializable id) {
        WmsOtherOutbound outbound = outboundMapper.selectOneById(id);
        if (outbound == null) {
            return null;
        }

        WmsOtherOutboundVO vo = new WmsOtherOutboundVO();
        BeanUtil.copyProperties(outbound, vo);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherOutboundDetail.class)
                .where(WmsOtherOutboundDetail::getOutboundId).eq(id);
        List<WmsOtherOutboundDetail> details = detailMapper.selectListByQuery(qw);
        vo.setDetails(details);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsOtherOutboundSaveDTO dto) {
        WmsOtherOutbound outbound = new WmsOtherOutbound();
        BeanUtil.copyProperties(dto, outbound);

        outbound.setOrderNo(generateOrderNo());
        outbound.setStatus(0);
        outbound.setTotalAmount(BigDecimal.ZERO);
        outbound.setCreateTime(LocalDateTime.now());

        outboundMapper.insert(outbound);

        BigDecimal totalAmount = saveDetails(outbound.getId(), dto.getItems());

        outbound.setTotalAmount(totalAmount);
        outboundMapper.update(outbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsOtherOutboundSaveDTO dto) {
        WmsOtherOutbound outbound = outboundMapper.selectOneById(dto.getId());
        if (outbound == null) {
            throw new RuntimeException("出库单不存在");
        }

        BeanUtil.copyProperties(dto, outbound);
        outbound.setUpdateTime(LocalDateTime.now());
        outboundMapper.update(outbound);

        QueryWrapper deleteQw = QueryWrapper.create()
                .where(WmsOtherOutboundDetail::getOutboundId).eq(dto.getId());
        detailMapper.deleteByQuery(deleteQw);

        saveDetails(dto.getId(), dto.getItems());
    }

    private BigDecimal saveDetails(Long outboundId, List<WmsOtherOutboundItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (WmsOtherOutboundItemDTO item : items) {
            WmsOtherOutboundDetail detail = new WmsOtherOutboundDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setOutboundId(outboundId);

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
        WmsOtherOutbound outbound = outboundMapper.selectOneById(id);
        if (outbound == null) {
            throw new RuntimeException("出库单不存在");
        }

        outbound.setStatus(1);
        outbound.setUpdateTime(LocalDateTime.now());
        outboundMapper.update(outbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Serializable id) {
        WmsOtherOutbound outbound = outboundMapper.selectOneById(id);
        if (outbound == null) {
            throw new RuntimeException("出库单不存在");
        }

        outbound.setStatus(2);
        outbound.setApproveTime(LocalDateTime.now());
        outbound.setUpdateTime(LocalDateTime.now());
        outboundMapper.update(outbound);

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherOutboundDetail.class)
                .where(WmsOtherOutboundDetail::getOutboundId).eq(id);
        List<WmsOtherOutboundDetail> details = detailMapper.selectListByQuery(qw);

        for (WmsOtherOutboundDetail detail : details) {
            WmsStockAdjustDTO adjustDTO = new WmsStockAdjustDTO();
            adjustDTO.setProductId(detail.getProductId());
            adjustDTO.setWarehouseId(outbound.getWarehouseId());
            adjustDTO.setQuantity(detail.getQuantity());
            adjustDTO.setPrice(detail.getPrice());
            adjustDTO.setRecordType(2);
            adjustDTO.setOrderType("other_outbound");
            adjustDTO.setOrderNo(outbound.getOrderNo());
            stockService.adjust(adjustDTO);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        WmsOtherOutbound outbound = outboundMapper.selectOneById(id);
        if (outbound != null && outbound.getStatus() > 0) {
            throw new RuntimeException("已提交的出库单不能删除");
        }

        QueryWrapper qw = QueryWrapper.create()
                .from(WmsOtherOutboundDetail.class)
                .where(WmsOtherOutboundDetail::getOutboundId).eq(id);
        detailMapper.deleteByQuery(qw);

        outboundMapper.deleteById(id);
    }

    private String generateOrderNo() {
        return "OO" + System.currentTimeMillis();
    }
}
