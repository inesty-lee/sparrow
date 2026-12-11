package org.clean.system.export.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.export.vo.ExportLogVO;

public interface SysExportLogService {

    Page<ExportLogVO> page(int pageNumber, int pageSize, String exportType, Long exporterId);

    ExportLogVO getById(Long id);

    void delete(Long id);
}
