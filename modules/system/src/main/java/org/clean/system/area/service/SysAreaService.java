package org.clean.system.area.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.area.dto.AreaModifyDTO;
import org.clean.system.area.dto.AreaSaveDTO;
import org.clean.system.area.entity.SysArea;
import org.clean.system.area.entity.SysAreaVersion;
import org.clean.system.area.query.AreaPageQuery;

import java.io.Serializable;
import java.util.List;

public interface SysAreaService {

    Page<SysArea> pageArea(Page<SysArea> areaPage, AreaPageQuery areaPageQuery);

    List<SysArea> listArea(AreaPageQuery areaPageQuery);

    Page<SysArea> treePage(Page<SysArea> page);

    List<SysArea> tree();

    List<SysAreaVersion> listVersions();

    void saveArea(AreaSaveDTO areaSaveDTO);

    void updateArea(AreaModifyDTO areaModifyDTO);

    void deleteArea(Serializable serializableId);
}
