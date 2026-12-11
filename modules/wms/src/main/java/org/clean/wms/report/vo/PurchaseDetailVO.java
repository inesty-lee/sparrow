package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PurchaseDetailVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long purchaseId;

    private String orderNo;

    private String warehouseName;

    private LocalDate purchaseDate;

    private String productName;

    private String productCode;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private Integer status;

    private LocalDate approveTime;
}
