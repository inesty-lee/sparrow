package org.clean.wms.sale.vo;

import lombok.Data;
import org.clean.wms.sale.entity.WmsSaleDetail;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsSaleDetailVO extends WmsSaleDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String productName;
    private String productCode;
    private String unit;
    private String spec;
    private String warehouseName;
    private BigDecimal subtotal;
    private String categoryName;
}
