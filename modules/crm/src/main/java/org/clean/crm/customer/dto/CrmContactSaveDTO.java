package org.clean.crm.customer.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CrmContactSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long customerId;

    private String contactName;

    private String position;

    private String mobile;

    private String phone;

    private String email;

    private Integer gender;

    private String remark;

    private Integer isPrimary;

    private Integer sort;
}
