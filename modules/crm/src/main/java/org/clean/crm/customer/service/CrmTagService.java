package org.clean.crm.customer.service;

import org.clean.crm.customer.dto.CrmTagSaveDTO;

import java.io.Serializable;
import java.util.List;

public interface CrmTagService {

    List<?> listAll();

    void saveTag(CrmTagSaveDTO dto);

    void updateTag(CrmTagSaveDTO dto);

    void deleteTag(Serializable id);

    void addCustomerTag(Long customerId, Long tagId);

    void removeCustomerTag(Long customerId, Long tagId);

    List<?> listTagsByCustomerId(Long customerId);
}
