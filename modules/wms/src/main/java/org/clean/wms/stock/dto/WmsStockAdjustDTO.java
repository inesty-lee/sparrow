package org.clean.wms.stock.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsStockAdjustDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long productId;
    private Long warehouseId;
    private BigDecimal quantity;
    private Integer recordType;
    private String orderType;
    private String orderNo;
    private BigDecimal price;
    private BigDecimal amount;
}
