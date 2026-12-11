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
@Table(value = "crm_customer_tag")
public class CrmCustomerTag extends Model<CrmCustomerTag> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long customerId;

    private Long tagId;

    private LocalDateTime createTime;
}
