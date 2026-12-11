package org.clean.wms.product.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WmsProductSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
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
    private Integer sort;
    private String description;
    private String detail;
    private String images;
    private String remark;
}
