package org.clean.wms.product.query;

import lombok.Data;

@Data
public class WmsProductQuery {
    private String keyword;
    private String name;
    private String code;
    private Long categoryId;
    private Integer status;
}
