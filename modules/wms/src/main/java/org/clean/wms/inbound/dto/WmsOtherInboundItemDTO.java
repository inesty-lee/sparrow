package org.clean.wms.inbound.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsOtherInboundItemDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long productId;
    private BigDecimal quantity;
    private BigDecimal price;
    private String remark;
}
