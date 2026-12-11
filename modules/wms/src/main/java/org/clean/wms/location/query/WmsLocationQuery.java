package org.clean.wms.location.query;

import lombok.Data;

@Data
public class WmsLocationQuery {
    private String locationCode;
    private String locationName;
    private Long warehouseId;
    private Integer status;
}
