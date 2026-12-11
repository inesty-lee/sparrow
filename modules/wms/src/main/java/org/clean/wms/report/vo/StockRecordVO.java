package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StockRecordVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String productName;

    private String productCode;

    private String warehouseName;

    private String orderType;

    private String orderNo;

    private Integer recordType;

    private BigDecimal quantity;

    private BigDecimal beforeQuantity;

    private BigDecimal afterQuantity;

    private BigDecimal amount;

    private LocalDateTime createTime;
}
