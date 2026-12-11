package org.clean.wms.product.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class WmsCategorySaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long parentId;
    private Integer level;
    private Integer sort;
    private Integer status;
}
