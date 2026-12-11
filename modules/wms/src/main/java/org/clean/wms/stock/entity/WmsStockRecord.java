package org.clean.wms.stock.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_record")
public class WmsStockRecord extends BaseEntityWithoutTenant<WmsStockRecord> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long productId;

    private Long warehouseId;

    private String orderType;

    private String orderNo;

    private Integer recordType;

    private BigDecimal quantity;

    private BigDecimal beforeQuantity;

    private BigDecimal afterQuantity;

    private BigDecimal price;

    private BigDecimal amount;

    private String operator;
}
