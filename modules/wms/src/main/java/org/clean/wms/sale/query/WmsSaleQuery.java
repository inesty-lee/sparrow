package org.clean.wms.sale.query;

import lombok.Data;

@Data
public class WmsSaleQuery {
    private String orderNo;
    private String customerName;
    private String orderDateStart;
    private String orderDateEnd;
    private Integer status;
}
