package org.clean.wms.customer.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_customer")
public class WmsCustomer extends BaseEntity<WmsCustomer> {

    @Id(keyType = KeyType.Auto)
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
