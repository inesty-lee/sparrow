package org.clean.wms.supplier.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.supplier.dto.WmsSupplierSaveDTO;
import org.clean.wms.supplier.entity.WmsSupplier;
import org.clean.wms.supplier.query.WmsSupplierQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsSupplierService {

    Page<WmsSupplier> page(Page<WmsSupplier> page, WmsSupplierQuery query);

    List<WmsSupplier> list(WmsSupplierQuery query);

    WmsSupplier getById(Serializable id);

    void save(WmsSupplierSaveDTO dto);

    void update(WmsSupplierSaveDTO dto);

    void delete(Serializable id);
}
