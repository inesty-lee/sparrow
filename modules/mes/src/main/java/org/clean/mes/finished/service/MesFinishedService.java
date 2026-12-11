package org.clean.mes.finished.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.finished.dto.MesFinishedSaveDTO;
import org.clean.mes.finished.entity.MesFinishedRecord;
import org.clean.mes.finished.query.MesFinishedQuery;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public interface MesFinishedService {

    Page<MesFinishedRecord> page(Page<MesFinishedRecord> page, MesFinishedQuery query);

    List<MesFinishedRecord> list(MesFinishedQuery query);

    MesFinishedRecord getById(Serializable id);

    void save(MesFinishedSaveDTO dto);

    void delete(Serializable id);

    Map<String, Object> getStatistics();
}
