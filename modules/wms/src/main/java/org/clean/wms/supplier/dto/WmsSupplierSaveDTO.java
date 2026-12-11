package org.clean.wms.supplier.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsSupplierSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String code;
    private String contact;
    private String phone;
    private String mobile;
    private String email;
    private String address;
    private String taxNo;
    private String bank;
    private String account;
    private Integer status;
}
