package org.clean.crm.customer.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data(staticConstructor = "create")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Table(value = "crm_contact")
public class CrmContact extends Model<CrmContact> {

    @Id(keyType = KeyType.Auto)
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

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
