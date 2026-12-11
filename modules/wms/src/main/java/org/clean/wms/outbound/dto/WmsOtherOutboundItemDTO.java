package org.clean.wms.outbound.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsOtherOutboundItemDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long productId;
    private BigDecimal quantity;
    private BigDecimal price;
    private String remark;
}
