package org.clean.wms.location.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsLocationSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long warehouseId;
    private String locationCode;
    private String locationName;
    private String zone;
    private String shelf;
    private String layer;
    private String position;
    private Integer locationType;
    private Integer status;
    private String remark;
}
