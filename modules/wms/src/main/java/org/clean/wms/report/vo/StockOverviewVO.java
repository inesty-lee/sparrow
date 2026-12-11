package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class StockOverviewVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Integer totalProducts;

    private Integer totalWarehouses;

    private BigDecimal totalStockQuantity;

    private BigDecimal totalStockAmount;

    private Integer lowStockCount;

    private Integer alertCount;
}
