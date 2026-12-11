package org.clean.mes.material.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_pick_material_detail")
public class MesPickMaterialDetail extends BaseEntityWithoutTenant<MesPickMaterialDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long pickId;

    private Long materialId;

    private String materialName;

    private String spec;

    private String unit;

    private BigDecimal planQuantity;

    private BigDecimal actualQuantity;
}
