package org.clean.wms.warehouse.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.warehouse.dto.WmsWarehouseSaveDTO;
import org.clean.wms.warehouse.entity.WmsWarehouse;
import org.clean.wms.warehouse.mapper.WmsWarehouseMapper;
import org.clean.wms.warehouse.query.WmsWarehouseQuery;
import org.clean.wms.warehouse.service.WmsWarehouseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.warehouse.entity.table.WmsWarehouseTableDef.WMS_WAREHOUSE;

@Service
@RequiredArgsConstructor
public class WmsWarehouseServiceImpl implements WmsWarehouseService {

    private final WmsWarehouseMapper warehouseMapper;

    @Override
    public Page<WmsWarehouse> page(Page<WmsWarehouse> page, WmsWarehouseQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_WAREHOUSE)
                .where(WMS_WAREHOUSE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_WAREHOUSE.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_WAREHOUSE.CODE.like(query.getCode()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_WAREHOUSE.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_WAREHOUSE.CREATE_TIME.desc());
        return warehouseMapper.paginate(page, qw);
    }

    @Override
    public List<WmsWarehouse> list(WmsWarehouseQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_WAREHOUSE)
                .where(WMS_WAREHOUSE.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_WAREHOUSE.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_WAREHOUSE.CODE.like(query.getCode()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_WAREHOUSE.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_WAREHOUSE.CREATE_TIME.desc());
        return warehouseMapper.selectListByQuery(qw);
    }

    @Override
    public WmsWarehouse getById(Serializable id) {
        return warehouseMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsWarehouseSaveDTO dto) {
        WmsWarehouse warehouse = new WmsWarehouse();
        BeanUtil.copyProperties(dto, warehouse);

        if (warehouse.getStatus() == null) {
            warehouse.setStatus(1);
        }
        if (warehouse.getCreateTime() == null) {
            warehouse.setCreateTime(LocalDateTime.now());
        }

        warehouseMapper.insert(warehouse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsWarehouseSaveDTO dto) {
        WmsWarehouse warehouse = warehouseMapper.selectOneById(dto.getId());
        if (warehouse == null) {
            throw new RuntimeException("仓库不存在");
        }

        BeanUtil.copyProperties(dto, warehouse);
        warehouse.setUpdateTime(LocalDateTime.now());
        warehouseMapper.update(warehouse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        warehouseMapper.deleteById(id);
    }
}
