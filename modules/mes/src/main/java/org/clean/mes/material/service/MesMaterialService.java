package org.clean.mes.material.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.material.dto.MesMaterialSaveDTO;
import org.clean.mes.material.entity.MesMaterial;
import org.clean.mes.material.query.MesMaterialQuery;

import java.io.Serializable;
import java.util.List;

public interface MesMaterialService {

    Page<MesMaterial> page(Page<MesMaterial> page, MesMaterialQuery query);

    List<MesMaterial> list(MesMaterialQuery query);

    MesMaterial getById(Serializable id);

    void save(MesMaterialSaveDTO dto);

    void update(MesMaterialSaveDTO dto);

    void delete(Serializable id);
}
