package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MonthlyTrendVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String month;

    private BigDecimal inboundAmount;

    private BigDecimal outboundAmount;

    private BigDecimal purchaseAmount;

    private BigDecimal saleAmount;
}
