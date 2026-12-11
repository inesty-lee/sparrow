package org.clean.wms.check.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.check.dto.WmsStockCheckSaveDTO;
import org.clean.wms.check.entity.WmsStockCheck;
import org.clean.wms.check.entity.WmsStockCheckDetail;
import org.clean.wms.check.query.WmsStockCheckQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsStockCheckService {

    Page<WmsStockCheck> page(Page<WmsStockCheck> page, WmsStockCheckQuery query);

    List<WmsStockCheck> list(WmsStockCheckQuery query);

    WmsStockCheck getById(Serializable id);

    List<WmsStockCheckDetail> getDetails(Long checkId);

    void save(WmsStockCheckSaveDTO dto);

    void update(WmsStockCheckSaveDTO dto);

    void delete(Serializable id);

    void approve(Long id);

    void complete(Long id);

    void cancel(Long id);
}
