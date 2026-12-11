package org.clean.wms.warehouse.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsWarehouseSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String code;
    private String address;
    private String manager;
    private String phone;
    private Integer type;
    private Integer status;
}
