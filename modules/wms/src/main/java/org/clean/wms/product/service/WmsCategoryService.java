package org.clean.wms.product.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.product.dto.WmsCategorySaveDTO;
import org.clean.wms.product.entity.WmsCategory;
import org.clean.wms.product.query.WmsCategoryQuery;

import java.io.Serializable;
import java.util.List;

public interface WmsCategoryService {

    Page<WmsCategory> page(Page<WmsCategory> page, WmsCategoryQuery query);

    List<WmsCategory> list(WmsCategoryQuery query);

    WmsCategory getById(Serializable id);

    void save(WmsCategorySaveDTO dto);

    void update(WmsCategorySaveDTO dto);

    void delete(Serializable id);
}
