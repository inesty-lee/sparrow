package org.clean.wms.alert.query;

import lombok.Data;

@Data
public class WmsStockAlertQuery {

    private Long productId;

    private Long warehouseId;

    private Integer alertType;

    private Integer alertLevel;

    private Integer status;
}
