package org.clean.wms.location.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.location.dto.WmsLocationSaveDTO;
import org.clean.wms.location.entity.WmsLocation;
import org.clean.wms.location.mapper.WmsLocationMapper;
import org.clean.wms.location.query.WmsLocationQuery;
import org.clean.wms.location.service.WmsLocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.location.entity.table.WmsLocationTableDef.WMS_LOCATION;

@Service
@RequiredArgsConstructor
public class WmsLocationServiceImpl implements WmsLocationService {

    private final WmsLocationMapper locationMapper;

    @Override
    public Page<WmsLocation> page(Page<WmsLocation> page, WmsLocationQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_LOCATION)
                .where(WMS_LOCATION.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getLocationCode())) {
            qw.and(WMS_LOCATION.LOCATION_CODE.like(query.getLocationCode()));
        }
        if (StrUtil.isNotBlank(query.getLocationName())) {
            qw.and(WMS_LOCATION.LOCATION_NAME.like(query.getLocationName()));
        }
        if (query.getWarehouseId() != null) {
            qw.and(WMS_LOCATION.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_LOCATION.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_LOCATION.CREATE_TIME.desc());
        return locationMapper.paginate(page, qw);
    }

    @Override
    public List<WmsLocation> list(WmsLocationQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_LOCATION)
                .where(WMS_LOCATION.STATUS.eq(1));

        if (query.getWarehouseId() != null) {
            qw.and(WMS_LOCATION.WAREHOUSE_ID.eq(query.getWarehouseId()));
        }

        qw.orderBy(WMS_LOCATION.LOCATION_CODE.asc());
        return locationMapper.selectListByQuery(qw);
    }

    @Override
    public WmsLocation getById(Serializable id) {
        return locationMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsLocationSaveDTO dto) {
        WmsLocation location = new WmsLocation();
        BeanUtil.copyProperties(dto, location);

        if (location.getStatus() == null) {
            location.setStatus(1);
        }
        if (location.getCreateTime() == null) {
            location.setCreateTime(LocalDateTime.now());
        }

        locationMapper.insert(location);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsLocationSaveDTO dto) {
        WmsLocation location = locationMapper.selectOneById(dto.getId());
        if (location == null) {
            throw new RuntimeException("库位不存在");
        }

        BeanUtil.copyProperties(dto, location);
        location.setUpdateTime(LocalDateTime.now());
        locationMapper.update(location);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        locationMapper.deleteById(id);
    }
}
