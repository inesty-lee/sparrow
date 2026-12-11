package org.clean.wms.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class WmsOrderCreateDTO implements Serializable {

    private Long addressId;

    private List<OrderProduct> products;

    private String remark;

    private BigDecimal totalAmount;

    @Data
    public static class OrderProduct implements Serializable {
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal price;
        private Integer quantity;
    }
}
