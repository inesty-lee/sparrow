package org.clean.mes.bom.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_bom")
public class MesBom extends BaseEntity<MesBom> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String bomCode;

    private String bomName;

    private Long productId;

    private String productName;

    private String productSpec;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal lossRate;

    private Integer status;
}
