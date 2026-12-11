package org.clean.wms.address.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_address")
public class WmsAddress extends BaseEntity<WmsAddress> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long userId;

    private String name;

    private String phone;

    private String province;

    private String city;

    private String district;

    private String detail;

    private Boolean isDefault;
}
