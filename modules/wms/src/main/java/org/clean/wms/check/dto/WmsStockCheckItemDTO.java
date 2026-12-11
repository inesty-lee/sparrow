package org.clean.wms.check.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WmsStockCheckItemDTO {

    private Long productId;

    private Long warehouseId;

    private BigDecimal systemQuantity;

    private BigDecimal actualQuantity;

    private String remark;
}
