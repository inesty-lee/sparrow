package org.clean.wms.warehouse.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.warehouse.dto.WmsWarehouseSaveDTO;
import org.clean.wms.warehouse.entity.WmsWarehouse;
import org.clean.wms.warehouse.query.WmsWarehouseQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsWarehouseService {

    Page<WmsWarehouse> page(Page<WmsWarehouse> page, WmsWarehouseQuery query);

    List<WmsWarehouse> list(WmsWarehouseQuery query);

    WmsWarehouse getById(Serializable id);

    void save(WmsWarehouseSaveDTO dto);

    void update(WmsWarehouseSaveDTO dto);

    void delete(Serializable id);
}
