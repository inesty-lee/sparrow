package org.clean.crm.customer.service;

import org.clean.crm.customer.dto.CrmContactSaveDTO;

import java.io.Serializable;
import java.util.List;

public interface CrmContactService {

    List<?> listByCustomerId(Long customerId);

    void saveContact(CrmContactSaveDTO dto);

    void updateContact(CrmContactSaveDTO dto);

    void deleteContact(Serializable id);
}
