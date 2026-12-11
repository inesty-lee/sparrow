package org.clean.mes.workorder.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.mes.workorder.dto.MesWorkOrderRecordDTO;
import org.clean.mes.workorder.dto.MesWorkOrderSaveDTO;
import org.clean.mes.workorder.entity.MesWorkOrder;
import org.clean.mes.workorder.entity.MesWorkOrderRecord;
import org.clean.mes.workorder.query.MesWorkOrderQuery;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public interface MesWorkOrderService {

    Page<MesWorkOrder> page(Page<MesWorkOrder> page, MesWorkOrderQuery query);

    List<MesWorkOrder> list(MesWorkOrderQuery query);

    MesWorkOrder getById(Serializable id);

    void save(MesWorkOrderSaveDTO dto);

    void update(MesWorkOrderSaveDTO dto);

    void delete(Serializable id);

    void start(Long id);

    void pause(Long id);

    void complete(Long id);

    void cancel(Long id);

    List<MesWorkOrderRecord> getRecords(Long workOrderId);

    void addRecord(MesWorkOrderRecordDTO dto);

    Map<String, Object> getStatistics();
}
