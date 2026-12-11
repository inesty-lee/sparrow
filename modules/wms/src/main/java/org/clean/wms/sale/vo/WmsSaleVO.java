package org.clean.wms.sale.vo;

import lombok.Data;
import org.clean.wms.sale.entity.WmsSale;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class WmsSaleVO extends WmsSale implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String warehouseName;
    private List<WmsSaleDetailVO> items;
}
