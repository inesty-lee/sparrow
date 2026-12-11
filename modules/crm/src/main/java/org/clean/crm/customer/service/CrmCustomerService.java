package org.clean.crm.customer.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.crm.customer.dto.CrmCustomerModifyDTO;
import org.clean.crm.customer.dto.CrmCustomerSaveDTO;
import org.clean.crm.customer.entity.CrmCustomer;
import org.clean.crm.customer.query.CrmCustomerQuery;

import java.io.Serializable;
import java.util.List;

public interface CrmCustomerService {

    Page<CrmCustomer> pageCustomer(Page<CrmCustomer> page, CrmCustomerQuery query);

    List<CrmCustomer> listCustomer(CrmCustomerQuery query);

    CrmCustomer getById(Serializable id);

    void saveCustomer(CrmCustomerSaveDTO dto);

    void updateCustomer(CrmCustomerModifyDTO dto);

    void deleteCustomer(Serializable id);

    void assignOwner(Long customerId, Long userId, String userName);
}
