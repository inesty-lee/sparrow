package org.clean.crm.customer.query;

import lombok.Data;

@Data
public class CrmCustomerQuery {
    private String customerName;
    private String mobile;
    private Integer level;
    private String industry;
    private Integer status;
    private Long userId;
}
