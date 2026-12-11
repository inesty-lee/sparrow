package org.clean.wms.product.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_unit")
public class WmsUnit extends BaseEntity<WmsUnit> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String name;

    private Integer status;

    private Integer sort;
}
