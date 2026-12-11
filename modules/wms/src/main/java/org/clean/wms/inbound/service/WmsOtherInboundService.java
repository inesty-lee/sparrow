package org.clean.wms.inbound.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.inbound.dto.WmsOtherInboundSaveDTO;
import org.clean.wms.inbound.entity.WmsOtherInbound;
import org.clean.wms.inbound.query.WmsOtherInboundQuery;
import org.clean.wms.inbound.vo.WmsOtherInboundVO;

import java.io.Serializable;

public interface WmsOtherInboundService {

    Page<WmsOtherInbound> page(Page<WmsOtherInbound> page, WmsOtherInboundQuery query);

    WmsOtherInboundVO getDetailById(Serializable id);

    void save(WmsOtherInboundSaveDTO dto);

    void update(WmsOtherInboundSaveDTO dto);

    void submit(Serializable id);

    void approve(Serializable id);

    void delete(Serializable id);
}
