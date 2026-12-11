package org.clean.wms.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.product.dto.WmsUnitSaveDTO;
import org.clean.wms.product.entity.WmsUnit;
import org.clean.wms.product.mapper.WmsUnitMapper;
import org.clean.wms.product.query.WmsUnitQuery;
import org.clean.wms.product.service.WmsUnitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.product.entity.table.WmsUnitTableDef.WMS_UNIT;

@Service
@RequiredArgsConstructor
public class WmsUnitServiceImpl implements WmsUnitService {

    private final WmsUnitMapper unitMapper;

    @Override
    public Page<WmsUnit> page(Page<WmsUnit> page, WmsUnitQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_UNIT)
                .where(WMS_UNIT.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_UNIT.NAME.like(query.getName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_UNIT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_UNIT.SORT.asc(), WMS_UNIT.CREATE_TIME.desc());
        return unitMapper.paginate(page, qw);
    }

    @Override
    public List<WmsUnit> list(WmsUnitQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_UNIT)
                .where(WMS_UNIT.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_UNIT.NAME.like(query.getName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_UNIT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_UNIT.SORT.asc(), WMS_UNIT.CREATE_TIME.desc());
        return unitMapper.selectListByQuery(qw);
    }

    @Override
    public WmsUnit getById(Serializable id) {
        return unitMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsUnitSaveDTO dto) {
        WmsUnit unit = new WmsUnit();
        BeanUtil.copyProperties(dto, unit);

        if (unit.getSort() == null) {
            unit.setSort(0);
        }
        if (unit.getStatus() == null) {
            unit.setStatus(1);
        }
        if (unit.getCreateTime() == null) {
            unit.setCreateTime(LocalDateTime.now());
        }

        unitMapper.insert(unit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsUnitSaveDTO dto) {
        WmsUnit unit = unitMapper.selectOneById(dto.getId());
        if (unit == null) {
            throw new RuntimeException("单位不存在");
        }

        BeanUtil.copyProperties(dto, unit);
        unit.setUpdateTime(LocalDateTime.now());
        unitMapper.update(unit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        unitMapper.deleteById(id);
    }
}
