package org.clean.mes.material.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_material")
public class MesMaterial extends BaseEntity<MesMaterial> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String materialCode;

    private String materialName;

    private String materialType;

    private String spec;

    private String unit;

    private BigDecimal minStock;

    private BigDecimal maxStock;

    private Integer status;
}
