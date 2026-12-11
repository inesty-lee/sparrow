package org.clean.wms.address.service;

import org.clean.wms.address.dto.WmsAddressSaveDTO;
import org.clean.wms.address.entity.WmsAddress;

import java.util.List;

public interface WmsAddressService {

    List<WmsAddress> list(Long userId);

    WmsAddress getDefault(Long userId);

    WmsAddress getById(Long userId, Long id);

    void save(Long userId, WmsAddressSaveDTO dto);

    void remove(Long userId, Long id);

    void setDefault(Long userId, Long id);
}
