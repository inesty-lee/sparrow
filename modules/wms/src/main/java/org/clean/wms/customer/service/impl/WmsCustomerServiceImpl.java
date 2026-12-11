package org.clean.wms.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.customer.dto.WmsCustomerSaveDTO;
import org.clean.wms.customer.entity.WmsCustomer;
import org.clean.wms.customer.mapper.WmsCustomerMapper;
import org.clean.wms.customer.query.WmsCustomerQuery;
import org.clean.wms.customer.service.WmsCustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.customer.entity.table.WmsCustomerTableDef.WMS_CUSTOMER;

@Service
@RequiredArgsConstructor
public class WmsCustomerServiceImpl implements WmsCustomerService {

    private final WmsCustomerMapper customerMapper;

    @Override
    public Page<WmsCustomer> page(Page<WmsCustomer> page, WmsCustomerQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_CUSTOMER)
                .where(WMS_CUSTOMER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_CUSTOMER.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_CUSTOMER.CODE.like(query.getCode()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_CUSTOMER.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_CUSTOMER.CREATE_TIME.desc());
        return customerMapper.paginate(page, qw);
    }

    @Override
    public List<WmsCustomer> list(WmsCustomerQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_CUSTOMER)
                .where(WMS_CUSTOMER.STATUS.eq(1));

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_CUSTOMER.NAME.like(query.getName()));
        }

        qw.orderBy(WMS_CUSTOMER.CREATE_TIME.desc());
        return customerMapper.selectListByQuery(qw);
    }

    @Override
    public WmsCustomer getById(Serializable id) {
        return customerMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsCustomerSaveDTO dto) {
        WmsCustomer customer = new WmsCustomer();
        BeanUtil.copyProperties(dto, customer);

        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }
        if (customer.getCreateTime() == null) {
            customer.setCreateTime(LocalDateTime.now());
        }

        customerMapper.insert(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsCustomerSaveDTO dto) {
        WmsCustomer customer = customerMapper.selectOneById(dto.getId());
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        BeanUtil.copyProperties(dto, customer);
        customer.setUpdateTime(LocalDateTime.now());
        customerMapper.update(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        customerMapper.deleteById(id);
    }
}
