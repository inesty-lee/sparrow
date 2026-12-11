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
@Table(value = "crm_record")
public class CrmRecord extends Model<CrmRecord> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long customerId;

    private Long contactId;

    private Long userId;

    private String userName;

    private Integer recordType;

    private String recordContent;

    private String nextPlan;

    private LocalDateTime nextTime;

    private LocalDateTime createTime;
}
