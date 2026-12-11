package org.clean.wms.report.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InboundSummaryVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Integer totalOrders;

    private BigDecimal totalQuantity;

    private BigDecimal totalAmount;

    private Integer purchaseCount;

    private Integer otherInboundCount;
}
