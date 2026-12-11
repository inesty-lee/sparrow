package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ProductRankVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long productId;

    private String productCode;

    private String productName;

    private String categoryName;

    private String unitName;

    private BigDecimal totalQuantity;

    private BigDecimal totalAmount;

    private Integer orderCount;
}
