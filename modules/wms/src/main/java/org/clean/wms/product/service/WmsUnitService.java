package org.clean.wms.product.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.product.dto.WmsUnitSaveDTO;
import org.clean.wms.product.entity.WmsUnit;
import org.clean.wms.product.query.WmsUnitQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsUnitService {

    Page<WmsUnit> page(Page<WmsUnit> page, WmsUnitQuery query);

    List<WmsUnit> list(WmsUnitQuery query);

    WmsUnit getById(Serializable id);

    void save(WmsUnitSaveDTO dto);

    void update(WmsUnitSaveDTO dto);

    void delete(Serializable id);
}
