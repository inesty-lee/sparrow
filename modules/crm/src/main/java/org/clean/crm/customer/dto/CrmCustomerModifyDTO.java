package org.clean.crm.customer.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CrmCustomerModifyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String customerName;

    private String customerCode;

    private Long userId;

    private String userName;

    private Long deptId;

    private String industry;

    private Integer level;

    private String source;

    private String mobile;

    private String phone;

    private String email;

    private String website;

    private String address;

    private String province;

    private String city;

    private String district;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String description;

    private Integer status;

    private Integer sort;

    private LocalDateTime nextFollowTime;
}
