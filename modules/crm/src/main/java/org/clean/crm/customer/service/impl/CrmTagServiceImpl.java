package org.clean.crm.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.crm.customer.dto.CrmTagSaveDTO;
import org.clean.crm.customer.entity.CrmCustomerTag;
import org.clean.crm.customer.entity.CrmTag;
import org.clean.crm.customer.mapper.CrmCustomerTagMapper;
import org.clean.crm.customer.mapper.CrmTagMapper;
import org.clean.crm.customer.service.CrmTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.clean.crm.customer.entity.table.CrmCustomerTagTableDef.CRM_CUSTOMER_TAG;
import static org.clean.crm.customer.entity.table.CrmTagTableDef.CRM_TAG;

@Service
@RequiredArgsConstructor
public class CrmTagServiceImpl implements CrmTagService {

    private final CrmTagMapper tagMapper;
    private final CrmCustomerTagMapper customerTagMapper;

    @Override
    public List<?> listAll() {
        return tagMapper.selectListByQuery(
                QueryWrapper.create()
                        .from(CRM_TAG)
                        .orderBy(CRM_TAG.SORT.asc(), CRM_TAG.CREATE_TIME.desc())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTag(CrmTagSaveDTO dto) {
        CrmTag tag = CrmTag.create();
        BeanUtil.copyProperties(dto, tag);

        if (tag.getSort() == null) {
            tag.setSort(0);
        }
        if (tag.getCreateTime() == null) {
            tag.setCreateTime(LocalDateTime.now());
        }

        tagMapper.insert(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(CrmTagSaveDTO dto) {
        CrmTag tag = tagMapper.selectOneById(dto.getId());
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }

        BeanUtil.copyProperties(dto, tag);
        tagMapper.update(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Serializable id) {
        customerTagMapper.deleteByQuery(
                QueryWrapper.create()
                        .from(CRM_CUSTOMER_TAG)
                        .where(CRM_CUSTOMER_TAG.TAG_ID.eq((Long) id))
        );
        tagMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCustomerTag(Long customerId, Long tagId) {
        CrmCustomerTag existing = customerTagMapper.selectOneByQuery(
                QueryWrapper.create()
                        .from(CRM_CUSTOMER_TAG)
                        .where(CRM_CUSTOMER_TAG.CUSTOMER_ID.eq(customerId))
                        .and(CRM_CUSTOMER_TAG.TAG_ID.eq(tagId))
        );
        if (existing != null) {
            return;
        }

        CrmCustomerTag ct = CrmCustomerTag.create();
        ct.setCustomerId(customerId);
        ct.setTagId(tagId);
        ct.setCreateTime(LocalDateTime.now());
        customerTagMapper.insert(ct);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeCustomerTag(Long customerId, Long tagId) {
        customerTagMapper.deleteByQuery(
                QueryWrapper.create()
                        .from(CRM_CUSTOMER_TAG)
                        .where(CRM_CUSTOMER_TAG.CUSTOMER_ID.eq(customerId))
                        .and(CRM_CUSTOMER_TAG.TAG_ID.eq(tagId))
        );
    }

    @Override
    public List<?> listTagsByCustomerId(Long customerId) {
        List<CrmCustomerTag> customerTags = customerTagMapper.selectListByQuery(
                QueryWrapper.create()
                        .from(CRM_CUSTOMER_TAG)
                        .where(CRM_CUSTOMER_TAG.CUSTOMER_ID.eq(customerId))
        );

        if (customerTags.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> tagIds = customerTags.stream()
                .map(CrmCustomerTag::getTagId)
                .collect(Collectors.toList());

        return tagMapper.selectListByIds(tagIds);
    }
}
