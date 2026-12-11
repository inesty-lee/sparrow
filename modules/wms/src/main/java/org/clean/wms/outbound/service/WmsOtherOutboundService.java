package org.clean.wms.outbound.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.outbound.dto.WmsOtherOutboundSaveDTO;
import org.clean.wms.outbound.entity.WmsOtherOutbound;
import org.clean.wms.outbound.query.WmsOtherOutboundQuery;
import org.clean.wms.outbound.vo.WmsOtherOutboundVO;

import java.io.Serializable;

public interface WmsOtherOutboundService {

    Page<WmsOtherOutbound> page(Page<WmsOtherOutbound> page, WmsOtherOutboundQuery query);

    WmsOtherOutboundVO getDetailById(Serializable id);

    void save(WmsOtherOutboundSaveDTO dto);

    void update(WmsOtherOutboundSaveDTO dto);

    void submit(Serializable id);

    void approve(Serializable id);

    void delete(Serializable id);
}
