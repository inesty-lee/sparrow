package org.clean.wms.supplier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.supplier.dto.WmsSupplierSaveDTO;
import org.clean.wms.supplier.entity.WmsSupplier;
import org.clean.wms.supplier.mapper.WmsSupplierMapper;
import org.clean.wms.supplier.query.WmsSupplierQuery;
import org.clean.wms.supplier.service.WmsSupplierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.supplier.entity.table.WmsSupplierTableDef.WMS_SUPPLIER;

@Service
@RequiredArgsConstructor
public class WmsSupplierServiceImpl implements WmsSupplierService {

    private final WmsSupplierMapper supplierMapper;

    @Override
    public Page<WmsSupplier> page(Page<WmsSupplier> page, WmsSupplierQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_SUPPLIER)
                .where(WMS_SUPPLIER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_SUPPLIER.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_SUPPLIER.CODE.like(query.getCode()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_SUPPLIER.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_SUPPLIER.CREATE_TIME.desc());
        return supplierMapper.paginate(page, qw);
    }

    @Override
    public List<WmsSupplier> list(WmsSupplierQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_SUPPLIER)
                .where(WMS_SUPPLIER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_SUPPLIER.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_SUPPLIER.CODE.like(query.getCode()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_SUPPLIER.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_SUPPLIER.CREATE_TIME.desc());
        return supplierMapper.selectListByQuery(qw);
    }

    @Override
    public WmsSupplier getById(Serializable id) {
        return supplierMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsSupplierSaveDTO dto) {
        WmsSupplier supplier = new WmsSupplier();
        BeanUtil.copyProperties(dto, supplier);

        if (supplier.getStatus() == null) {
            supplier.setStatus(1);
        }
        if (supplier.getCreateTime() == null) {
            supplier.setCreateTime(LocalDateTime.now());
        }

        supplierMapper.insert(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsSupplierSaveDTO dto) {
        WmsSupplier supplier = supplierMapper.selectOneById(dto.getId());
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }

        BeanUtil.copyProperties(dto, supplier);
        supplier.setUpdateTime(LocalDateTime.now());
        supplierMapper.update(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        supplierMapper.deleteById(id);
    }
}
