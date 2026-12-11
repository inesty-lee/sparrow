package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class StockByWarehouseVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long warehouseId;

    private String warehouseName;

    private Integer productCount;

    private BigDecimal totalQuantity;

    private BigDecimal totalAmount;
}
