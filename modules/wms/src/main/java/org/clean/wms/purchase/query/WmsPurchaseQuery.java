package org.clean.wms.purchase.query;

import lombok.Data;

@Data
public class WmsPurchaseQuery {
    private String orderNo;
    private Long supplierId;
    private String orderDateStart;
    private String orderDateEnd;
    private Integer status;
}
