package org.clean.wms.sale.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.sale.dto.WmsSaleSaveDTO;
import org.clean.wms.sale.entity.WmsSale;
import org.clean.wms.sale.query.WmsSaleQuery;
import org.clean.wms.sale.vo.WmsSaleVO;

import java.io.Serializable;
import java.util.List;

public interface WmsSaleService {

    Page<WmsSaleVO> page(Page<WmsSaleVO> page, WmsSaleQuery query);

    List<WmsSale> list(WmsSaleQuery query);

    WmsSale getById(Serializable id);

    WmsSaleVO getDetailById(Serializable id);

    void save(WmsSaleSaveDTO dto);

    void update(WmsSaleSaveDTO dto);

    void delete(Serializable id);

    void approve(Long id);

    void ship(Long id);

    void cancel(Long id);
}
