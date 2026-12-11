package org.clean.mes.material.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_pick_material")
public class MesPickMaterial extends BaseEntity<MesPickMaterial> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String pickNo;

    private Long workOrderId;

    private String workOrderNo;

    private Long warehouseId;

    private String warehouseName;

    private Integer status;

    private BigDecimal totalQuantity;

    private String picker;

    private LocalDateTime pickTime;
}
