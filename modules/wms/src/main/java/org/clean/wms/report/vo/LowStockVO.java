package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LowStockVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long productId;

    private String productCode;

    private String productName;

    private Long warehouseId;

    private String warehouseName;

    private BigDecimal currentStock;

    private BigDecimal minStock;

    private BigDecimal shortage;
}
