package org.clean.mes.workorder.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_work_order_record")
public class MesWorkOrderRecord extends BaseEntityWithoutTenant<MesWorkOrderRecord> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long workOrderId;

    private String orderNo;

    private Integer recordType;

    private BigDecimal quantity;

    private BigDecimal qualifiedQuantity;

    private BigDecimal rejectQuantity;

    private String rejectReason;

    private Long workStationId;

    private String workStationName;

    private String operator;
}
