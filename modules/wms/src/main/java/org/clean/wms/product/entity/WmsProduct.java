package org.clean.wms.product.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_product")
public class WmsProduct extends BaseEntity<WmsProduct> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String pid;

    private String name;

    private String code;

    private Long categoryId;

    private Long unitId;

    private String spec;

    private String model;

    private String color;

    private BigDecimal weight;

    private BigDecimal price;

    private BigDecimal costPrice;

    private BigDecimal minStock;

    private BigDecimal maxStock;

    private String imageUrl;

    private String barCode;

    private Integer status;

    private String description;

    private String detail;

    private String images;

    private Integer sort;
}
