package org.clean.wms.cart.service;

import org.clean.wms.cart.dto.WmsCartAddDTO;
import org.clean.wms.cart.dto.WmsCartUpdateDTO;
import org.clean.wms.cart.vo.WmsCartVO;

import java.io.Serializable;
import java.util.List;

public interface WmsCartService {

    List<WmsCartVO> list(Long userId);

    void add(Long userId, WmsCartAddDTO dto);

    void update(Long userId, WmsCartUpdateDTO dto);

    void remove(Long userId, Serializable id);

    void clear(Long userId);

    Integer count(Long userId);
}
