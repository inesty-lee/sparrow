package org.clean.wms.inbound.query;

import lombok.Data;

@Data
public class WmsOtherInboundQuery {
    private String orderNo;
    private Long warehouseId;
    private Integer inboundType;
    private Integer status;
}
