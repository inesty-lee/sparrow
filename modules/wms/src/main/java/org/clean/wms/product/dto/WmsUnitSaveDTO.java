package org.clean.wms.product.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsUnitSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Integer status;
    private Integer sort;
}
