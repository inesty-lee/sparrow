package org.clean.wms.catalog.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 对外展示的商品分类。
 */
@Data
public class CatalogCategoryVO implements Serializable {

    private Long id;
    private String name;
    private Long parentId;
    private Integer sort;
}
