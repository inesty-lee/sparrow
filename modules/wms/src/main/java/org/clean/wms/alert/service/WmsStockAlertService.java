package org.clean.wms.alert.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.alert.dto.WmsStockAlertSaveDTO;
import org.clean.wms.alert.entity.WmsStockAlert;
import org.clean.wms.alert.query.WmsStockAlertQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsStockAlertService {

    Page<WmsStockAlert> page(Page<WmsStockAlert> page, WmsStockAlertQuery query);

    List<WmsStockAlert> list(WmsStockAlertQuery query);

    WmsStockAlert getById(Serializable id);

    void save(WmsStockAlertSaveDTO dto);

    void update(WmsStockAlertSaveDTO dto);

    void delete(Serializable id);

    void handle(Long id);

    void checkStockAlert();

    void checkStockAlert(Long productId, Long warehouseId);

    List<WmsStockAlert> getUnhandleAlerts();
}
