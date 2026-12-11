package org.clean.wms.catalog.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 对外展示的商品（列表）。
 */
@Data
public class CatalogProductVO implements Serializable {

    private Long id;
    private String pid;
    private String name;
    private String spec;
    private String model;
    private String color;
    private BigDecimal price;
    private String imageUrl;
    private Long categoryId;
    private String description;
    private Integer sort;
}
