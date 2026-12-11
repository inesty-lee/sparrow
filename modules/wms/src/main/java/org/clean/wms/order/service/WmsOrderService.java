package org.clean.wms.order.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.order.dto.WmsOrderCreateDTO;
import org.clean.wms.order.vo.WmsOrderStatsVO;
import org.clean.wms.order.vo.WmsOrderVO;

public interface WmsOrderService {

    Page<WmsOrderVO> page(Long userId, Page<WmsOrderVO> page, Integer status);

    Page<WmsOrderVO> adminPage(Page<WmsOrderVO> page, Integer status);

    WmsOrderVO getById(Long userId, Long id);

    WmsOrderVO create(Long userId, WmsOrderCreateDTO dto);

    void confirm(Long id);

    void complete(Long id);

    void cancel(Long userId, Long id);

    WmsOrderStatsVO getStats();
}
