package org.clean.wms.location.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.location.dto.WmsLocationSaveDTO;
import org.clean.wms.location.entity.WmsLocation;
import org.clean.wms.location.query.WmsLocationQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsLocationService {

    Page<WmsLocation> page(Page<WmsLocation> page, WmsLocationQuery query);

    List<WmsLocation> list(WmsLocationQuery query);

    WmsLocation getById(Serializable id);

    void save(WmsLocationSaveDTO dto);

    void update(WmsLocationSaveDTO dto);

    void delete(Serializable id);
}
