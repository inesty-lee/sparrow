package org.clean.system.sms.service;

import org.clean.system.sms.dto.SmsPlatformDTO;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.vo.SmsPlatformVO;

import java.util.List;

public interface SysSmsPlatformService {

    List<SmsPlatformVO> list();

    SmsPlatformVO getById(Long id);

    void save(SmsPlatformDTO dto);

    void update(SmsPlatformDTO dto);

    void delete(Long id);

    void setDefault(Long id);

    void updateState(Long id, Integer state);

    SysSmsPlatform getEnabledById(Long id);

    List<SysSmsPlatform> listEnabled();
}
