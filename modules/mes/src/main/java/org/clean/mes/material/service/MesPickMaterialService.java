package org.clean.mes.material.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.material.dto.MesPickMaterialSaveDTO;
import org.clean.mes.material.entity.MesPickMaterial;
import org.clean.mes.material.entity.MesPickMaterialDetail;

import java.io.Serializable;
import java.util.List;

public interface MesPickMaterialService {

    Page<MesPickMaterial> page(Page<MesPickMaterial> page);

    List<MesPickMaterial> list();

    MesPickMaterial getById(Serializable id);

    MesPickMaterial createByWorkOrder(Long workOrderId);

    void save(MesPickMaterialSaveDTO dto);

    void delete(Serializable id);

    void confirmPick(Long id);

    void cancel(Long id);

    List<MesPickMaterialDetail> getDetails(Long pickId);
}
