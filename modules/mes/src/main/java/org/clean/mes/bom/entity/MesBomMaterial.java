package org.clean.mes.bom.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_bom_material")
public class MesBomMaterial extends BaseEntityWithoutTenant<MesBomMaterial> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long bomId;

    private Long materialId;

    private String materialName;

    private String materialSpec;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal lossRate;

    private BigDecimal totalQuantity;

    private Integer sort;
}
