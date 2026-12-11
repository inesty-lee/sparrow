package org.clean.wms.stock.query;

import lombok.Data;

@Data
public class WmsStockQuery {
    private Long productId;
    private Long warehouseId;
    private String keyword;
}
