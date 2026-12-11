package org.clean.system.sms.service;

import org.clean.system.sms.dto.SmsTemplateDTO;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.clean.system.sms.vo.SmsTemplateVO;

import java.util.List;

public interface SysSmsTemplateService {

    List<SmsTemplateVO> list(Long platformId, String scene, Integer state);

    SmsTemplateVO getById(Long id);

    SysSmsTemplate getEntityById(Long id);

    void save(SmsTemplateDTO dto);

    void update(SmsTemplateDTO dto);

    void delete(Long id);

    void updateState(Long id, Integer state);

    List<SysSmsTemplate> listEnabledByScene(String scene);
}
