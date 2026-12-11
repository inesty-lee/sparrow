package org.clean.wms.supplier.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_supplier")
public class WmsSupplier extends BaseEntity<WmsSupplier> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String name;

    private String code;

    private String contact;

    private String phone;

    private String mobile;

    private String email;

    private String address;

    private String taxNo;

    private String bank;

    private String account;

    private Integer status;
}
