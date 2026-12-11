package org.clean.mes.workorder.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_work_order")
public class MesWorkOrder extends BaseEntity<MesWorkOrder> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String orderNo;

    private String orderName;

    private Long productId;

    private String productName;

    private String productSpec;

    private Long bomId;

    private BigDecimal planQuantity;

    private BigDecimal doneQuantity;

    private BigDecimal qualifiedQuantity;

    private BigDecimal qualifiedRate;

    private LocalDate planStartDate;

    private LocalDate planEndDate;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

    private Integer priority;

    private Long workStationId;

    private String workStationName;

    private Integer status;

    private String createUser;
}
