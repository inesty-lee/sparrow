package org.clean.mes.material.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.bom.entity.MesBom;
import org.clean.mes.bom.entity.MesBomMaterial;
import org.clean.mes.bom.mapper.MesBomMapper;
import org.clean.mes.bom.mapper.MesBomMaterialMapper;
import org.clean.mes.material.dto.MesPickMaterialItemDTO;
import org.clean.mes.material.dto.MesPickMaterialSaveDTO;
import org.clean.mes.material.entity.MesPickMaterial;
import org.clean.mes.material.entity.MesPickMaterialDetail;
import org.clean.mes.material.mapper.MesPickMaterialDetailMapper;
import org.clean.mes.material.mapper.MesPickMaterialMapper;
import org.clean.mes.material.service.MesPickMaterialService;
import org.clean.mes.workorder.entity.MesWorkOrder;
import org.clean.mes.workorder.mapper.MesWorkOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.clean.mes.bom.entity.table.MesBomMaterialTableDef.MES_BOM_MATERIAL;
import static org.clean.mes.material.entity.table.MesPickMaterialDetailTableDef.MES_PICK_MATERIAL_DETAIL;
import static org.clean.mes.material.entity.table.MesPickMaterialTableDef.MES_PICK_MATERIAL;

@Service
@RequiredArgsConstructor
public class MesPickMaterialServiceImpl implements MesPickMaterialService {

    private final MesPickMaterialMapper pickMaterialMapper;
    private final MesPickMaterialDetailMapper detailMapper;
    private final MesWorkOrderMapper workOrderMapper;
    private final MesBomMapper bomMapper;
    private final MesBomMaterialMapper bomMaterialMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public Page<MesPickMaterial> page(Page<MesPickMaterial> page) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PICK_MATERIAL)
                .where(MES_PICK_MATERIAL.ID.isNotNull())
                .orderBy(MES_PICK_MATERIAL.CREATE_TIME.desc());
        return pickMaterialMapper.paginate(page, qw);
    }

    @Override
    public List<MesPickMaterial> list() {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PICK_MATERIAL)
                .where(MES_PICK_MATERIAL.ID.isNotNull())
                .orderBy(MES_PICK_MATERIAL.CREATE_TIME.desc());
        return pickMaterialMapper.selectListByQuery(qw);
    }

    @Override
    public MesPickMaterial getById(Serializable id) {
        return pickMaterialMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MesPickMaterial createByWorkOrder(Long workOrderId) {
        MesWorkOrder workOrder = workOrderMapper.selectOneById(workOrderId);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        MesBom bom = bomMapper.selectOneById(workOrder.getBomId());
        if (bom == null) {
            throw new RuntimeException("BOM不存在");
        }

        QueryWrapper bomMaterialsQuery = QueryWrapper.create()
                .from(MES_BOM_MATERIAL)
                .where(MES_BOM_MATERIAL.BOM_ID.eq(workOrder.getBomId()))
                .orderBy(MES_BOM_MATERIAL.SORT.asc());
        List<MesBomMaterial> bomMaterials = bomMaterialMapper.selectListByQuery(bomMaterialsQuery);

        MesPickMaterial pick = new MesPickMaterial();
        pick.setPickNo(generatePickNo());
        pick.setWorkOrderId(workOrderId);
        pick.setWorkOrderNo(workOrder.getOrderNo());
        pick.setStatus(1);
        pick.setTotalQuantity(BigDecimal.ZERO);
        pick.setCreateTime(LocalDateTime.now());
        pickMaterialMapper.insert(pick);

        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal ratio = BigDecimal.ZERO;
        if (bom.getQuantity() != null && bom.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
            ratio = workOrder.getPlanQuantity().divide(bom.getQuantity(), 4, RoundingMode.HALF_UP);
        }

        for (MesBomMaterial bomMaterial : bomMaterials) {
            MesPickMaterialDetail detail = new MesPickMaterialDetail();
            detail.setPickId(pick.getId());
            detail.setMaterialId(bomMaterial.getMaterialId());
            detail.setMaterialName(bomMaterial.getMaterialName());
            detail.setSpec(bomMaterial.getMaterialSpec());
            detail.setUnit(bomMaterial.getUnit());

            BigDecimal planQty = BigDecimal.ZERO;
            if (bomMaterial.getQuantity() != null) {
                planQty = bomMaterial.getQuantity().multiply(ratio);
                if (bomMaterial.getLossRate() != null) {
                    BigDecimal lossRate = BigDecimal.ONE.add(bomMaterial.getLossRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                    planQty = planQty.multiply(lossRate);
                }
            }
            detail.setPlanQuantity(planQty);
            detail.setActualQuantity(BigDecimal.ZERO);
            detail.setCreateTime(LocalDateTime.now());
            detailMapper.insert(detail);

            totalQty = totalQty.add(planQty);
        }

        pick.setTotalQuantity(totalQty);
        pickMaterialMapper.update(pick);

        return pick;
    }

    private String generatePickNo() {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String prefix = "PM" + dateStr;

        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PICK_MATERIAL)
                .where(MES_PICK_MATERIAL.PICK_NO.like(prefix + "%"))
                .orderBy(MES_PICK_MATERIAL.PICK_NO.desc())
                .limit(1);

        MesPickMaterial lastPick = pickMaterialMapper.selectOneByQuery(qw);

        int sequence = 1;
        if (lastPick != null) {
            String lastNo = lastPick.getPickNo();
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
    public void save(MesPickMaterialSaveDTO dto) {
        MesPickMaterial pick = new MesPickMaterial();
        BeanUtil.copyProperties(dto, pick);

        if (pick.getStatus() == null) {
            pick.setStatus(1);
        }
        pick.setCreateTime(LocalDateTime.now());

        pickMaterialMapper.insert(pick);

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            BigDecimal totalQty = BigDecimal.ZERO;
            for (MesPickMaterialItemDTO item : dto.getItems()) {
                MesPickMaterialDetail detail = new MesPickMaterialDetail();
                detail.setPickId(pick.getId());
                detail.setMaterialId(item.getMaterialId());
                detail.setMaterialName(item.getMaterialName());
                detail.setSpec(item.getSpec());
                detail.setUnit(item.getUnit());
                detail.setPlanQuantity(item.getPlanQuantity());
                detail.setActualQuantity(item.getActualQuantity());
                detail.setCreateTime(LocalDateTime.now());
                detailMapper.insert(detail);

                if (item.getPlanQuantity() != null) {
                    totalQty = totalQty.add(item.getPlanQuantity());
                }
            }
            pick.setTotalQuantity(totalQty);
            pickMaterialMapper.update(pick);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        detailMapper.deleteByQuery(QueryWrapper.create()
                .from(MES_PICK_MATERIAL_DETAIL)
                .where(MES_PICK_MATERIAL_DETAIL.PICK_ID.eq(id)));
        pickMaterialMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPick(Long id) {
        MesPickMaterial pick = pickMaterialMapper.selectOneById(id);
        if (pick == null) {
            throw new RuntimeException("领料单不存在");
        }

        pick.setStatus(2);
        pick.setPickTime(LocalDateTime.now());
        pick.setUpdateTime(LocalDateTime.now());
        pickMaterialMapper.update(pick);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        MesPickMaterial pick = pickMaterialMapper.selectOneById(id);
        if (pick == null) {
            throw new RuntimeException("领料单不存在");
        }

        pick.setStatus(3);
        pick.setUpdateTime(LocalDateTime.now());
        pickMaterialMapper.update(pick);
    }

    @Override
    public List<MesPickMaterialDetail> getDetails(Long pickId) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PICK_MATERIAL_DETAIL)
                .where(MES_PICK_MATERIAL_DETAIL.PICK_ID.eq(pickId))
                .orderBy(MES_PICK_MATERIAL_DETAIL.CREATE_TIME.asc());
        return detailMapper.selectListByQuery(qw);
    }
}
