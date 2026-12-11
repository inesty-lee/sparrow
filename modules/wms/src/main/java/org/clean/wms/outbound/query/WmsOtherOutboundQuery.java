package org.clean.wms.outbound.query;

import lombok.Data;

@Data
public class WmsOtherOutboundQuery {
    private String orderNo;
    private Long warehouseId;
    private Integer outboundType;
    private Integer status;
}
