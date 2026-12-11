package org.clean.system.export.service;

import org.clean.system.export.vo.ExportColumnConfig;
import org.clean.system.export.vo.ExportTemplateVO;

import java.util.List;

public interface SysExportTemplateService {

    List<ExportTemplateVO> listByModule(String moduleType, Long userId);

    ExportTemplateVO getById(Long id);

    ExportTemplateVO getDefaultTemplate(String moduleType, Long userId);

    Long saveOrUpdate(ExportTemplateVO vo);

    void delete(Long id);

    void setDefault(Long id, String moduleType, Long userId);

    List<ExportColumnConfig> getAvailableColumns(String moduleType);
}
