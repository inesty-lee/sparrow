package org.clean.wms.catalog.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 对外展示的商品（详情）。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CatalogProductDetailVO extends CatalogProductVO {

    private List<String> images;
    private String detail;
    private String unitName;
    private String categoryName;
}
