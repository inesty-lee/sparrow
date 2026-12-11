package org.clean.wms.stock.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.stock.dto.WmsStockAdjustDTO;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.entity.WmsStockRecord;
import org.clean.wms.stock.query.WmsStockQuery;
import org.clean.wms.stock.vo.WmsStockVO;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public interface WmsStockService {

    Page<WmsStockVO> page(Page<WmsStockVO> page, WmsStockQuery query);

    List<WmsStockVO> list(WmsStockQuery query);

    WmsStock getById(Serializable id);

    Page<WmsStockRecord> recordPage(Page<WmsStockRecord> page, WmsStockQuery query);

    void adjust(WmsStockAdjustDTO dto);

    void transferStock(Long productId, Long fromWarehouseId, Long toWarehouseId, BigDecimal quantity);
}
