package org.clean.crm.customer.service;

import org.clean.crm.customer.dto.CrmRecordSaveDTO;

import java.io.Serializable;
import java.util.List;

public interface CrmRecordService {

    List<?> listByCustomerId(Long customerId);

    void saveRecord(CrmRecordSaveDTO dto);

    void deleteRecord(Serializable id);
}
