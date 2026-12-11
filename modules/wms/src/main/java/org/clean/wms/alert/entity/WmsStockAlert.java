package org.clean.wms.alert.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_alert")
public class WmsStockAlert extends BaseEntity<WmsStockAlert> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long productId;

    private Long warehouseId;

    private BigDecimal currentStock;

    private BigDecimal minStock;

    private BigDecimal maxStock;

    private Integer alertType;

    private Integer alertLevel;

    private Integer status;

    private String remark;
}
