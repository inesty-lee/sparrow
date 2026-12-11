package org.clean.wms.customer.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.customer.dto.WmsCustomerSaveDTO;
import org.clean.wms.customer.entity.WmsCustomer;
import org.clean.wms.customer.query.WmsCustomerQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsCustomerService {

    Page<WmsCustomer> page(Page<WmsCustomer> page, WmsCustomerQuery query);

    List<WmsCustomer> list(WmsCustomerQuery query);

    WmsCustomer getById(Serializable id);

    void save(WmsCustomerSaveDTO dto);

    void update(WmsCustomerSaveDTO dto);

    void delete(Serializable id);
}
