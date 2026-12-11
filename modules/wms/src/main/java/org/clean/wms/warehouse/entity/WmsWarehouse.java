package org.clean.wms.warehouse.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_warehouse")
public class WmsWarehouse extends BaseEntity<WmsWarehouse> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String name;

    private String code;

    private String address;

    private String manager;

    private String phone;

    private Integer type;

    private Integer status;
}
