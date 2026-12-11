package org.clean.wms.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WmsOrderVO implements Serializable {

    private Long id;

    private String orderNo;

    private String customerName;

    private String customerPhone;

    private String customerAddress;

    private BigDecimal totalAmount;

    private Integer status;

    private String statusText;

    private String remark;

    private LocalDateTime createTime;

    private List<OrderProduct> products;

    @Data
    public static class OrderProduct implements Serializable {
        private Long productId;
        private String productName;
        private String productImage;
        private String productSpec;
        private BigDecimal price;
        private Integer quantity;
    }
}
