package org.clean.mes.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.workorder.dto.MesWorkOrderRecordDTO;
import org.clean.mes.workorder.dto.MesWorkOrderSaveDTO;
import org.clean.mes.workorder.entity.MesWorkOrder;
import org.clean.mes.workorder.entity.MesWorkOrderRecord;
import org.clean.mes.workorder.mapper.MesWorkOrderMapper;
import org.clean.mes.workorder.mapper.MesWorkOrderRecordMapper;
import org.clean.mes.workorder.query.MesWorkOrderQuery;
import org.clean.mes.workorder.service.MesWorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.clean.mes.workorder.entity.table.MesWorkOrderRecordTableDef.MES_WORK_ORDER_RECORD;
import static org.clean.mes.workorder.entity.table.MesWorkOrderTableDef.MES_WORK_ORDER;

@Service
@RequiredArgsConstructor
public class MesWorkOrderServiceImpl implements MesWorkOrderService {

    private final MesWorkOrderMapper workOrderMapper;
    private final MesWorkOrderRecordMapper recordMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public Page<MesWorkOrder> page(Page<MesWorkOrder> page, MesWorkOrderQuery query) {
        QueryWrapper qw = buildQueryWrapper(query);
        return workOrderMapper.paginate(page, qw);
    }

    @Override
    public List<MesWorkOrder> list(MesWorkOrderQuery query) {
        QueryWrapper qw = buildQueryWrapper(query);
        return workOrderMapper.selectListByQuery(qw);
    }

    private QueryWrapper buildQueryWrapper(MesWorkOrderQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_WORK_ORDER)
                .where(MES_WORK_ORDER.ID.isNotNull());

        if (query != null) {
            if (StrUtil.isNotBlank(query.getOrderNo())) {
                qw.and(MES_WORK_ORDER.ORDER_NO.like(query.getOrderNo()));
            }
            if (StrUtil.isNotBlank(query.getOrderName())) {
                qw.and(MES_WORK_ORDER.ORDER_NAME.like(query.getOrderName()));
            }
            if (query.getProductId() != null) {
                qw.and(MES_WORK_ORDER.PRODUCT_ID.eq(query.getProductId()));
            }
            if (query.getStatus() != null) {
                qw.and(MES_WORK_ORDER.STATUS.eq(query.getStatus()));
            }
            if (query.getStartDate() != null) {
                qw.and(MES_WORK_ORDER.PLAN_START_DATE.ge(query.getStartDate()));
            }
            if (query.getEndDate() != null) {
                qw.and(MES_WORK_ORDER.PLAN_END_DATE.le(query.getEndDate()));
            }
        }

        qw.orderBy(MES_WORK_ORDER.CREATE_TIME.desc());
        return qw;
    }

    @Override
    public MesWorkOrder getById(Serializable id) {
        return workOrderMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(MesWorkOrderSaveDTO dto) {
        MesWorkOrder workOrder = new MesWorkOrder();
        BeanUtil.copyProperties(dto, workOrder);

        workOrder.setOrderNo(generateOrderNo());
        workOrder.setStatus(1);
        workOrder.setDoneQuantity(BigDecimal.ZERO);
        workOrder.setQualifiedQuantity(BigDecimal.ZERO);
        workOrder.setQualifiedRate(BigDecimal.ZERO);
        if (workOrder.getCreateTime() == null) {
            workOrder.setCreateTime(LocalDateTime.now());
        }

        workOrderMapper.insert(workOrder);
    }

    private String generateOrderNo() {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String prefix = "WO" + dateStr;

        QueryWrapper qw = QueryWrapper.create()
                .from(MES_WORK_ORDER)
                .where(MES_WORK_ORDER.ORDER_NO.like(prefix + "%"))
                .orderBy(MES_WORK_ORDER.ORDER_NO.desc())
                .limit(1);

        MesWorkOrder lastOrder = workOrderMapper.selectOneByQuery(qw);

        int sequence = 1;
        if (lastOrder != null) {
            String lastNo = lastOrder.getOrderNo();
            if (lastNo.length() >= prefix.length() + 4) {
                String seqStr = lastNo.substring(prefix.length());
                try {
                    sequence = Integer.parseInt(seqStr) + 1;
                } catch (NumberFormatException ignored) {
                }
            }
        }

        return prefix + String.format("%04d", sequence);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MesWorkOrderSaveDTO dto) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(dto.getId());
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        BeanUtil.copyProperties(dto, workOrder);
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        workOrderMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long id) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(id);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        workOrder.setStatus(2);
        workOrder.setActualStartTime(LocalDateTime.now());
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pause(Long id) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(id);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        workOrder.setStatus(3);
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(id);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        workOrder.setStatus(4);
        workOrder.setActualEndTime(LocalDateTime.now());
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(id);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        workOrder.setStatus(5);
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.update(workOrder);
    }

    @Override
    public List<MesWorkOrderRecord> getRecords(Long workOrderId) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_WORK_ORDER_RECORD)
                .where(MES_WORK_ORDER_RECORD.WORK_ORDER_ID.eq(workOrderId))
                .orderBy(MES_WORK_ORDER_RECORD.CREATE_TIME.desc());
        return recordMapper.selectListByQuery(qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRecord(MesWorkOrderRecordDTO dto) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        MesWorkOrderRecord record = new MesWorkOrderRecord();
        BeanUtil.copyProperties(dto, record);
        record.setOrderNo(workOrder.getOrderNo());
        record.setCreateTime(LocalDateTime.now());

        recordMapper.insert(record);

        if (dto.getQualifiedQuantity() != null && dto.getQuantity() != null) {
            BigDecimal doneQty = workOrder.getDoneQuantity() != null ? workOrder.getDoneQuantity() : BigDecimal.ZERO;
            doneQty = doneQty.add(dto.getQuantity());
            workOrder.setDoneQuantity(doneQty);

            BigDecimal qualifiedQty = workOrder.getQualifiedQuantity() != null ? workOrder.getQualifiedQuantity() : BigDecimal.ZERO;
            qualifiedQty = qualifiedQty.add(dto.getQualifiedQuantity());
            workOrder.setQualifiedQuantity(qualifiedQty);

            if (doneQty.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal qualifiedRate = qualifiedQty.divide(doneQty, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                workOrder.setQualifiedRate(qualifiedRate);
            }

            workOrder.setUpdateTime(LocalDateTime.now());
            workOrderMapper.update(workOrder);
        }
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        long pendingCount = workOrderMapper.selectCountByQuery(QueryWrapper.create()
                .from(MES_WORK_ORDER).where(MES_WORK_ORDER.STATUS.eq(1)));
        long inProgressCount = workOrderMapper.selectCountByQuery(QueryWrapper.create()
                .from(MES_WORK_ORDER).where(MES_WORK_ORDER.STATUS.eq(2)));
        long pausedCount = workOrderMapper.selectCountByQuery(QueryWrapper.create()
                .from(MES_WORK_ORDER).where(MES_WORK_ORDER.STATUS.eq(3)));
        long completedCount = workOrderMapper.selectCountByQuery(QueryWrapper.create()
                .from(MES_WORK_ORDER).where(MES_WORK_ORDER.STATUS.eq(4)));
        long cancelledCount = workOrderMapper.selectCountByQuery(QueryWrapper.create()
                .from(MES_WORK_ORDER).where(MES_WORK_ORDER.STATUS.eq(5)));

        statistics.put("pending", pendingCount);
        statistics.put("inProgress", inProgressCount);
        statistics.put("paused", pausedCount);
        statistics.put("completed", completedCount);
        statistics.put("cancelled", cancelledCount);
        statistics.put("total", pendingCount + inProgressCount + pausedCount + completedCount + cancelledCount);

        return statistics;
    }
}
