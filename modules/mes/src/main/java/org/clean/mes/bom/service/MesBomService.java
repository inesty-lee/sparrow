package org.clean.mes.bom.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.bom.dto.MesBomSaveDTO;
import org.clean.mes.bom.entity.MesBom;
import org.clean.mes.bom.entity.MesBomMaterial;
import org.clean.mes.bom.query.MesBomQuery;

import java.io.Serializable;
import java.util.List;

public interface MesBomService {

    Page<MesBom> page(Page<MesBom> page, MesBomQuery query);

    List<MesBom> list(MesBomQuery query);

    MesBom getById(Serializable id);

    void save(MesBomSaveDTO dto);

    void update(MesBomSaveDTO dto);

    void delete(Serializable id);

    List<MesBomMaterial> getMaterials(Serializable bomId);
}
