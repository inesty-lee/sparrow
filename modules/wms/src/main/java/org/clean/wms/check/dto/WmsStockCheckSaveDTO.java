package org.clean.wms.check.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class WmsStockCheckSaveDTO {

    private Long id;

    private Long warehouseId;

    private LocalDate checkDate;

    private Integer checkType;

    private String remark;

    private List<WmsStockCheckItemDTO> items;
}
