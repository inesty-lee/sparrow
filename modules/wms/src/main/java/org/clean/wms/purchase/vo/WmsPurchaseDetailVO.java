package org.clean.wms.purchase.vo;

import lombok.Data;
import org.clean.wms.purchase.entity.WmsPurchaseDetail;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsPurchaseDetailVO extends WmsPurchaseDetail implements Serializable {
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
