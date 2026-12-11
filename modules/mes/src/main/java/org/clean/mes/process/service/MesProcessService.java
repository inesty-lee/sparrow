package org.clean.mes.process.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.process.dto.MesProcessSaveDTO;
import org.clean.mes.process.entity.MesProcess;
import org.clean.mes.process.query.MesProcessQuery;

import java.io.Serializable;
import java.util.List;

public interface MesProcessService {

    Page<MesProcess> page(Page<MesProcess> page, MesProcessQuery query);

    List<MesProcess> list(MesProcessQuery query);

    MesProcess getById(Serializable id);

    void save(MesProcessSaveDTO dto);

    void update(MesProcessSaveDTO dto);

    void delete(Serializable id);
}
