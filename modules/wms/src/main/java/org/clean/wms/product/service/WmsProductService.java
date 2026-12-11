package org.clean.wms.product.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.product.dto.WmsProductSaveDTO;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.query.WmsProductQuery;
import org.clean.wms.product.vo.WmsProductVO;

import java.io.Serializable;
import java.util.List;

public interface WmsProductService {

    Page<WmsProductVO> page(Page<WmsProductVO> page, WmsProductQuery query);

    List<WmsProduct> list(WmsProductQuery query);

    WmsProduct getById(Serializable id);

    WmsProduct getByPid(String pid);

    void save(WmsProductSaveDTO dto);

    void update(WmsProductSaveDTO dto);

    void delete(Serializable id);

    void toggleStatus(Long id);

    void online(Long id);

    void offline(Long id);
}
