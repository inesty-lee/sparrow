package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SaleDetailVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long saleId;

    private String orderNo;

    private String warehouseName;

    private String customerName;

    private LocalDate saleDate;

    private String productName;

    private String productCode;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private Integer status;

    private LocalDate approveTime;
}
