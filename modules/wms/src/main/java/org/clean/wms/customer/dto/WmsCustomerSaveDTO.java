package org.clean.wms.customer.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsCustomerSaveDTO implements Serializable {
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
    private BigDecimal creditLimit;
    private Integer creditDays;
    private Integer status;
    private String remark;
}
