package org.clean.crm.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.crm.customer.dto.CrmCustomerModifyDTO;
import org.clean.crm.customer.dto.CrmCustomerSaveDTO;
import org.clean.crm.customer.entity.CrmCustomer;
import org.clean.crm.customer.mapper.CrmCustomerMapper;
import org.clean.crm.customer.query.CrmCustomerQuery;
import org.clean.crm.customer.service.CrmCustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.crm.customer.entity.table.CrmCustomerTableDef.CRM_CUSTOMER;

@Service
@RequiredArgsConstructor
public class CrmCustomerServiceImpl implements CrmCustomerService {

    private final CrmCustomerMapper customerMapper;

    @Override
    public Page<CrmCustomer> pageCustomer(Page<CrmCustomer> page, CrmCustomerQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(CRM_CUSTOMER)
                .where(CRM_CUSTOMER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getCustomerName())) {
            qw.and(CRM_CUSTOMER.CUSTOMER_NAME.like(query.getCustomerName()));
        }
        if (StrUtil.isNotBlank(query.getMobile())) {
            qw.and(CRM_CUSTOMER.MOBILE.like(query.getMobile()));
        }
        if (query.getLevel() != null) {
            qw.and(CRM_CUSTOMER.LEVEL.eq(query.getLevel()));
        }
        if (StrUtil.isNotBlank(query.getIndustry())) {
            qw.and(CRM_CUSTOMER.INDUSTRY.like(query.getIndustry()));
        }
        if (query.getStatus() != null) {
            qw.and(CRM_CUSTOMER.STATUS.eq(query.getStatus()));
        }
        if (query.getUserId() != null) {
            qw.and(CRM_CUSTOMER.USER_ID.eq(query.getUserId()));
        }

        qw.orderBy(CRM_CUSTOMER.SORT.asc(), CRM_CUSTOMER.CREATE_TIME.desc());
        return customerMapper.paginate(page, qw);
    }

    @Override
    public List<CrmCustomer> listCustomer(CrmCustomerQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(CRM_CUSTOMER)
                .where(CRM_CUSTOMER.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getCustomerName())) {
            qw.and(CRM_CUSTOMER.CUSTOMER_NAME.like(query.getCustomerName()));
        }
        if (query.getStatus() != null) {
            qw.and(CRM_CUSTOMER.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(CRM_CUSTOMER.SORT.asc(), CRM_CUSTOMER.CREATE_TIME.desc());
        return customerMapper.selectListByQuery(qw);
    }

    @Override
    public CrmCustomer getById(Serializable id) {
        return customerMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCustomer(CrmCustomerSaveDTO dto) {
        CrmCustomer customer = CrmCustomer.create();
        BeanUtil.copyProperties(dto, customer);

        if (customer.getSort() == null) {
            customer.setSort(0);
        }
        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }
        if (customer.getCreateTime() == null) {
            customer.setCreateTime(LocalDateTime.now());
        }

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                customer.setUserId(user.getUserId());
                customer.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        customerMapper.insert(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomer(CrmCustomerModifyDTO dto) {
        CrmCustomer customer = customerMapper.selectOneById(dto.getId());
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        BeanUtil.copyProperties(dto, customer);
        customer.setUpdateTime(LocalDateTime.now());
        customerMapper.update(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Serializable id) {
        customerMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignOwner(Long customerId, Long userId, String userName) {
        CrmCustomer customer = customerMapper.selectOneById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }
        customer.setUserId(userId);
        customer.setUserName(userName);
        customer.setUpdateTime(LocalDateTime.now());
        customerMapper.update(customer);
    }
}
