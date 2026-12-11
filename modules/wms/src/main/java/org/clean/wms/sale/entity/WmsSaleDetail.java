package org.clean.wms.sale.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_sale_detail")
public class WmsSaleDetail extends BaseEntityWithoutTenant<WmsSaleDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long saleId;

    private Long productId;

    private Long unitId;

    private Long warehouseId;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private BigDecimal shippedQuantity;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;
}
