package org.clean.wms.purchase.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.purchase.dto.WmsPurchaseSaveDTO;
import org.clean.wms.purchase.entity.WmsPurchase;
import org.clean.wms.purchase.query.WmsPurchaseQuery;
import org.clean.wms.purchase.vo.WmsPurchaseVO;

import java.io.Serializable;
import java.util.List;

public interface WmsPurchaseService {

    Page<WmsPurchaseVO> page(Page<WmsPurchaseVO> page, WmsPurchaseQuery query);

    List<WmsPurchase> list(WmsPurchaseQuery query);

    WmsPurchaseVO getDetailById(Serializable id);

    void save(WmsPurchaseSaveDTO dto);

    void update(WmsPurchaseSaveDTO dto);

    void delete(Serializable id);

    void approve(Long id);

    void receive(Long id);

    void cancel(Long id);
}
