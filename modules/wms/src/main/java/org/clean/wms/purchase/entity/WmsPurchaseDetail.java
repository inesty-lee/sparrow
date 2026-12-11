package org.clean.wms.purchase.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_purchase_detail")
public class WmsPurchaseDetail extends BaseEntityWithoutTenant<WmsPurchaseDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long purchaseId;

    private Long productId;

    private Long unitId;

    private Long warehouseId;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private BigDecimal receivedQuantity;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;
}
