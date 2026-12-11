package org.clean.mes.finished.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.finished.dto.MesFinishedSaveDTO;
import org.clean.mes.finished.entity.MesFinishedRecord;
import org.clean.mes.finished.mapper.MesFinishedRecordMapper;
import org.clean.mes.finished.query.MesFinishedQuery;
import org.clean.mes.finished.service.MesFinishedService;
import org.clean.mes.workorder.entity.MesWorkOrder;
import org.clean.mes.workorder.mapper.MesWorkOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.clean.mes.finished.entity.table.MesFinishedRecordTableDef.MES_FINISHED_RECORD;

@Service
@RequiredArgsConstructor
public class MesFinishedServiceImpl implements MesFinishedService {

    private final MesFinishedRecordMapper finishedRecordMapper;
    private final MesWorkOrderMapper workOrderMapper;

    @Override
    public Page<MesFinishedRecord> page(Page<MesFinishedRecord> page, MesFinishedQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_FINISHED_RECORD)
                .where(MES_FINISHED_RECORD.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getRecordNo())) {
            qw.and(MES_FINISHED_RECORD.RECORD_NO.eq(query.getRecordNo()));
        }
        if (StrUtil.isNotBlank(query.getWorkOrderNo())) {
            qw.and(MES_FINISHED_RECORD.WORK_ORDER_NO.like(query.getWorkOrderNo()));
        }
        if (query.getProductId() != null) {
            qw.and(MES_FINISHED_RECORD.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_FINISHED_RECORD.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_FINISHED_RECORD.CREATE_TIME.desc());
        return finishedRecordMapper.paginate(page, qw);
    }

    @Override
    public List<MesFinishedRecord> list(MesFinishedQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_FINISHED_RECORD)
                .where(MES_FINISHED_RECORD.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getRecordNo())) {
            qw.and(MES_FINISHED_RECORD.RECORD_NO.eq(query.getRecordNo()));
        }
        if (StrUtil.isNotBlank(query.getWorkOrderNo())) {
            qw.and(MES_FINISHED_RECORD.WORK_ORDER_NO.like(query.getWorkOrderNo()));
        }
        if (query.getProductId() != null) {
            qw.and(MES_FINISHED_RECORD.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_FINISHED_RECORD.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_FINISHED_RECORD.CREATE_TIME.desc());
        return finishedRecordMapper.selectListByQuery(qw);
    }

    @Override
    public MesFinishedRecord getById(Serializable id) {
        return finishedRecordMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(MesFinishedSaveDTO dto) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        MesFinishedRecord record = new MesFinishedRecord();
        BeanUtil.copyProperties(dto, record);
        record.setRecordNo(generateRecordNo());
        record.setQualifiedQuantity(dto.getQualifiedQuantity() != null ? dto.getQualifiedQuantity() : dto.getQuantity());
        record.setRejectQuantity(dto.getRejectQuantity() != null ? dto.getRejectQuantity() : BigDecimal.ZERO);
        if (record.getStatus() == null) {
            record.setStatus(1);
        }
        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }

        finishedRecordMapper.insert(record);

        workOrder.setDoneQuantity(workOrder.getDoneQuantity().add(dto.getQuantity()));
        if (workOrder.getQualifiedQuantity() != null) {
            workOrder.setQualifiedQuantity(workOrder.getQualifiedQuantity().add(
                    dto.getQualifiedQuantity() != null ? dto.getQualifiedQuantity() : dto.getQuantity()));
        } else {
            workOrder.setQualifiedQuantity(
                    dto.getQualifiedQuantity() != null ? dto.getQualifiedQuantity() : dto.getQuantity());
        }
        if (workOrder.getDoneQuantity().compareTo(workOrder.getPlanQuantity()) >= 0) {
            workOrder.setStatus(4);
            workOrder.setActualEndTime(LocalDateTime.now());
        }
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        MesFinishedRecord record = finishedRecordMapper.selectOneById(id);
        if (record == null) {
            throw new RuntimeException("成品记录不存在");
        }

        MesWorkOrder workOrder = workOrderMapper.selectOneById(record.getWorkOrderId());
        if (workOrder != null) {
            workOrder.setDoneQuantity(workOrder.getDoneQuantity().subtract(record.getQuantity()));
            if (workOrder.getQualifiedQuantity() != null) {
                workOrder.setQualifiedQuantity(workOrder.getQualifiedQuantity().subtract(
                        record.getQualifiedQuantity() != null ? record.getQualifiedQuantity() : record.getQuantity()));
            }
            if (workOrder.getStatus() == 4 && workOrder.getDoneQuantity().compareTo(workOrder.getPlanQuantity()) < 0) {
                workOrder.setStatus(2);
                workOrder.setActualEndTime(null);
            }
            workOrder.setUpdateTime(LocalDateTime.now());
            workOrderMapper.update(workOrder);
        }

        finishedRecordMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        QueryWrapper qw = QueryWrapper.create()
                .from(MES_FINISHED_RECORD)
                .where(MES_FINISHED_RECORD.ID.isNotNull());

        List<MesFinishedRecord> records = finishedRecordMapper.selectListByQuery(qw);

        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalQualifiedQuantity = BigDecimal.ZERO;

        for (MesFinishedRecord record : records) {
            if (record.getQuantity() != null) {
                totalQuantity = totalQuantity.add(record.getQuantity());
            }
            if (record.getQualifiedQuantity() != null) {
                totalQualifiedQuantity = totalQualifiedQuantity.add(record.getQualifiedQuantity());
            }
        }

        result.put("totalQuantity", totalQuantity);
        result.put("totalQualifiedQuantity", totalQualifiedQuantity);

        BigDecimal qualifiedRate = BigDecimal.ZERO;
        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            qualifiedRate = totalQualifiedQuantity.divide(totalQuantity, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        result.put("qualifiedRate", qualifiedRate);

        return result;
    }

    private String generateRecordNo() {
        String prefix = "FR";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        return prefix + date + seq;
    }
}
