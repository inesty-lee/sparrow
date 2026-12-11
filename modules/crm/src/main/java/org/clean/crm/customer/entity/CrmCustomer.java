package org.clean.crm.customer.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data(staticConstructor = "create")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Table(value = "crm_customer")
public class CrmCustomer extends Model<CrmCustomer> {

    @Id(keyType = KeyType.Auto)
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

    private LocalDateTime lastFollowTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
