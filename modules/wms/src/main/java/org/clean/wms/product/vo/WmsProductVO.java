package org.clean.wms.product.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WmsProductVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String pid;

    private String name;

    private String code;

    private Long categoryId;

    private Long unitId;

    private String categoryName;

    private String unitName;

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

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
