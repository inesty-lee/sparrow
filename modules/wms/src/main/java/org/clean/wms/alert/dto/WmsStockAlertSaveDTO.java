package org.clean.wms.alert.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WmsStockAlertSaveDTO {

    private Long id;

    private Long productId;

    private Long warehouseId;

    private BigDecimal minStock;

    private BigDecimal maxStock;

    private String remark;
}
