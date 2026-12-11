package org.clean.mes.finished.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_finished_record")
public class MesFinishedRecord extends BaseEntity<MesFinishedRecord> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String recordNo;

    private Long workOrderId;

    private String workOrderNo;

    private Long productId;

    private String productName;

    private String productSpec;

    private String unit;

    private Long warehouseId;

    private String warehouseName;

    private BigDecimal quantity;

    private BigDecimal qualifiedQuantity;

    private BigDecimal rejectQuantity;

    private Integer status;

    private String handler;
}
