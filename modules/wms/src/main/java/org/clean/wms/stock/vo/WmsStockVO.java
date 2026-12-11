package org.clean.wms.stock.vo;

import lombok.Data;
import org.clean.wms.stock.entity.WmsStock;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsStockVO extends WmsStock implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String productName;
    private String productCode;
    private String warehouseName;
    private String spec;
    private String unitName;
    private Long unitId;
    private String categoryName;
}
