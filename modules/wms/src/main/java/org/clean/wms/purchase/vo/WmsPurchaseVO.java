package org.clean.wms.purchase.vo;

import lombok.Data;
import org.clean.wms.purchase.entity.WmsPurchase;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class WmsPurchaseVO extends WmsPurchase implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String supplierName;
    private String warehouseName;
    private List<WmsPurchaseDetailVO> items;
}
