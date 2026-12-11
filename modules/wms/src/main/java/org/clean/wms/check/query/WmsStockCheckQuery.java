package org.clean.wms.check.query;

import lombok.Data;

@Data
public class WmsStockCheckQuery {

    private String checkNo;

    private Long warehouseId;

    private Integer status;

    private String checkDateStart;

    private String checkDateEnd;
}
