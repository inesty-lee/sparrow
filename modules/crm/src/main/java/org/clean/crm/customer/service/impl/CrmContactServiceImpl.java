package org.clean.crm.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.crm.customer.dto.CrmContactSaveDTO;
import org.clean.crm.customer.entity.CrmContact;
import org.clean.crm.customer.mapper.CrmContactMapper;
import org.clean.crm.customer.service.CrmContactService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.clean.crm.customer.entity.table.CrmContactTableDef.CRM_CONTACT;

@Service
@RequiredArgsConstructor
public class CrmContactServiceImpl implements CrmContactService {

    private final CrmContactMapper contactMapper;

    @Override
    public List<?> listByCustomerId(Long customerId) {
        return contactMapper.selectListByQuery(
                QueryWrapper.create()
                        .from(CRM_CONTACT)
                        .where(CRM_CONTACT.CUSTOMER_ID.eq(customerId))
                        .orderBy(CRM_CONTACT.IS_PRIMARY.desc(), CRM_CONTACT.SORT.asc())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveContact(CrmContactSaveDTO dto) {
        CrmContact contact = CrmContact.create();
        BeanUtil.copyProperties(dto, contact);

        if (contact.getSort() == null) {
            contact.setSort(0);
        }
        if (contact.getCreateTime() == null) {
            contact.setCreateTime(LocalDateTime.now());
        }

        if (dto.getIsPrimary() != null && dto.getIsPrimary() == 1) {
            clearPrimaryContact(dto.getCustomerId());
        }

        contactMapper.insert(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateContact(CrmContactSaveDTO dto) {
        CrmContact contact = contactMapper.selectOneById(dto.getId());
        if (contact == null) {
            throw new RuntimeException("联系人不存在");
        }

        BeanUtil.copyProperties(dto, contact);
        contact.setUpdateTime(LocalDateTime.now());

        if (dto.getIsPrimary() != null && dto.getIsPrimary() == 1) {
            clearPrimaryContact(contact.getCustomerId());
        }

        contactMapper.update(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContact(java.io.Serializable id) {
        contactMapper.deleteById(id);
    }

    private void clearPrimaryContact(Long customerId) {
        List<CrmContact> contacts = contactMapper.selectListByQuery(
                QueryWrapper.create()
                        .from(CRM_CONTACT)
                        .where(CRM_CONTACT.CUSTOMER_ID.eq(customerId))
                        .and(CRM_CONTACT.IS_PRIMARY.eq(1))
        );
        for (CrmContact c : contacts) {
            c.setIsPrimary(0);
            contactMapper.update(c);
        }
    }
}
