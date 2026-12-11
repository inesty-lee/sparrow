package org.clean.wms.product.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_category")
public class WmsCategory extends BaseEntity<WmsCategory> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String name;

    private Long parentId;

    private Integer level;

    private Integer sort;

    private Integer status;
}
