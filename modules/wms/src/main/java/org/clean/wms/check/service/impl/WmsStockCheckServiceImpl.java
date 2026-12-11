package org.clean.wms.check.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.wms.check.dto.WmsStockCheckItemDTO;
import org.clean.wms.check.dto.WmsStockCheckSaveDTO;
import org.clean.wms.check.entity.WmsStockCheck;
import org.clean.wms.check.entity.WmsStockCheckDetail;
import org.clean.wms.check.mapper.WmsStockCheckDetailMapper;
import org.clean.wms.check.mapper.WmsStockCheckMapper;
import org.clean.wms.check.query.WmsStockCheckQuery;
import org.clean.wms.check.service.WmsStockCheckService;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.service.WmsStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.clean.wms.check.entity.table.WmsStockCheckTableDef.WMS_STOCK_CHECK;

@Service
@RequiredArgsConstructor
public class WmsStockCheckServiceImpl implements WmsStockCheckService {

    private final WmsStockCheckMapper checkMapper;
    private final WmsStockCheckDetailMapper detailMapper;
    private final WmsStockService stockService;

    @Override
    public Page<WmsStockCheck> page(Page<WmsStockCheck> page, WmsStockCheckQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_CHECK)
                .where(WMS_STOCK_CHECK.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getCheckNo())) {
            qw.and(WMS_STOCK_CHECK.CHECK_NO.like(query.getCheckNo()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK_CHECK.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_STOCK_CHECK.STATUS.eq(query.getStatus()));
        }
        if (StrUtil.isNotBlank(query.getCheckDateStart())) {
            qw.and(WMS_STOCK_CHECK.CHECK_DATE.ge(query.getCheckDateStart()));
        }
        if (StrUtil.isNotBlank(query.getCheckDateEnd())) {
            qw.and(WMS_STOCK_CHECK.CHECK_DATE.le(query.getCheckDateEnd()));
        }

        qw.orderBy(WMS_STOCK_CHECK.CREATE_TIME.desc());
        return checkMapper.paginate(page, qw);
    }

    @Override
    public List<WmsStockCheck> list(WmsStockCheckQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_STOCK_CHECK)
                .where(WMS_STOCK_CHECK.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getCheckNo())) {
            qw.and(WMS_STOCK_CHECK.CHECK_NO.like(query.getCheckNo()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_STOCK_CHECK.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_STOCK_CHECK.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_STOCK_CHECK.CREATE_TIME.desc());
        return checkMapper.selectListByQuery(qw);
    }

    @Override
    public WmsStockCheck getById(Serializable id) {
        return checkMapper.selectOneById(id);
    }

    @Override
    public List<WmsStockCheckDetail> getDetails(Long checkId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WmsStockCheckDetail::getCheckId).eq(checkId);
        return detailMapper.selectListByQuery(qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsStockCheckSaveDTO dto) {
        WmsStockCheck check = new WmsStockCheck();
        BeanUtil.copyProperties(dto, check);

        check.setCheckNo(generateCheckNo());
        check.setStatus(0);
        check.setCheckDate(dto.getCheckDate() != null ? dto.getCheckDate() : LocalDate.now());
        check.setCreateTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                check.setCreateUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        checkMapper.insert(check);
        saveItems(check.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsStockCheckSaveDTO dto) {
        WmsStockCheck check = checkMapper.selectOneById(dto.getId());
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }

        BeanUtil.copyProperties(dto, check);
        check.setUpdateTime(LocalDateTime.now());
        checkMapper.update(check);

        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsStockCheckDetail::getCheckId).eq(check.getId());
        List<WmsStockCheckDetail> existingDetails = detailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(existingDetails)) {
            detailMapper.deleteBatchByIds(existingDetails.stream().map(WmsStockCheckDetail::getId).toList());
        }

        saveItems(check.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        QueryWrapper detailQw = QueryWrapper.create()
                .where(WmsStockCheckDetail::getCheckId).eq(id);
        List<WmsStockCheckDetail> details = detailMapper.selectListByQuery(detailQw);
        if (!CollectionUtils.isEmpty(details)) {
            detailMapper.deleteBatchByIds(details.stream().map(WmsStockCheckDetail::getId).toList());
        }

        checkMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        WmsStockCheck check = checkMapper.selectOneById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }

        check.setStatus(1);
        check.setApproveTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                check.setApproveUser(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        check.setUpdateTime(LocalDateTime.now());
        checkMapper.update(check);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        WmsStockCheck check = checkMapper.selectOneById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }

        List<WmsStockCheckDetail> details = getDetails(id);
        for (WmsStockCheckDetail detail : details) {
            if (detail.getDifferenceQuantity() != null && detail.getDifferenceQuantity().compareTo(BigDecimal.ZERO) != 0) {
                WmsStockAdjustDTO adjustDTO = new WmsStockAdjustDTO();
                adjustDTO.setProductId(detail.getProductId());
                adjustDTO.setWarehouseId(detail.getWarehouseId());
                adjustDTO.setQuantity(detail.getDifferenceQuantity().abs());
                adjustDTO.setRecordType(detail.getDifferenceQuantity().compareTo(BigDecimal.ZERO) > 0 ? 1 : 2);
                adjustDTO.setOrderType("盘点调整");
                adjustDTO.setOrderNo(check.getCheckNo());
                stockService.adjust(adjustDTO);
            }
        }

        check.setStatus(2);
        check.setUpdateTime(LocalDateTime.now());
        checkMapper.update(check);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        WmsStockCheck check = checkMapper.selectOneById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }

        check.setStatus(3);
        check.setUpdateTime(LocalDateTime.now());
        checkMapper.update(check);
    }

    private void saveItems(Long checkId, List<WmsStockCheckItemDTO> items) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (WmsStockCheckItemDTO item : items) {
            WmsStockCheckDetail detail = new WmsStockCheckDetail();
            BeanUtil.copyProperties(item, detail);
            detail.setCheckId(checkId);
            if (item.getActualQuantity() != null && item.getSystemQuantity() != null) {
                detail.setDifferenceQuantity(item.getActualQuantity().subtract(item.getSystemQuantity()));
            }
            detailMapper.insert(detail);
        }
    }

    private String generateCheckNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        return "CK" + date + seq;
    }
}
