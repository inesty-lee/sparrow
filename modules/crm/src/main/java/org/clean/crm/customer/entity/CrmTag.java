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
@Table(value = "crm_tag")
public class CrmTag extends Model<CrmTag> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String tagName;

    private String color;

    private Integer sort;

    private LocalDateTime createTime;
}
