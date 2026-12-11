package org.clean.wms.stock.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock")
public class WmsStock extends BaseEntity<WmsStock> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long productId;

    private Long warehouseId;

    private BigDecimal quantity;

    private BigDecimal availableQuantity;

    private BigDecimal lockedQuantity;

    private BigDecimal costPrice;
}
