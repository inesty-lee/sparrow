package org.clean.wms.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsOrderProductVO implements Serializable {

    private Long id;

    private Long saleId;

    private Long productId;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private String productName;

    private String productImage;

    private String productSpec;
}
