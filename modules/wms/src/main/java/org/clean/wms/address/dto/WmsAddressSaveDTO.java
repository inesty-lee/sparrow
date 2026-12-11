package org.clean.wms.address.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WmsAddressSaveDTO implements Serializable {

    private Long id;

    private String name;

    private String phone;

    private String province;

    private String city;

    private String district;

    private String detail;

    private Boolean isDefault;
}
