package org.clean.wms.transfer.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.transfer.dto.WmsStockTransferSaveDTO;
import org.clean.wms.transfer.entity.WmsStockTransfer;
import org.clean.wms.transfer.query.WmsStockTransferQuery;
import org.clean.wms.transfer.vo.WmsStockTransferVO;

import java.io.Serializable;

public interface WmsStockTransferService {

    Page<WmsStockTransfer> page(Page<WmsStockTransfer> page, WmsStockTransferQuery query);

    WmsStockTransferVO getDetailById(Serializable id);

    void save(WmsStockTransferSaveDTO dto);

    void update(WmsStockTransferSaveDTO dto);

    void submit(Serializable id);

    void approve(Serializable id);

    void reject(Serializable id);

    void delete(Serializable id);
}
