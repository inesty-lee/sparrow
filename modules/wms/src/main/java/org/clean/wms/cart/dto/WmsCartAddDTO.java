package org.clean.wms.cart.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsCartAddDTO implements Serializable {

    private Long productId;

    private Integer quantity;

    private BigDecimal price;
}
