package org.clean.wms.cart.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WmsCartVO implements Serializable {

    private Long id;

    private Long productId;

    private String productPid;

    private String productName;

    private String productImage;

    private String productImages;

    private String productCode;

    private Integer quantity;

    private BigDecimal price;

    private Boolean selected;

    private BigDecimal subtotal;

    private Integer stock;

    private LocalDateTime createTime;
}
