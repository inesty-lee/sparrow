package org.clean.wms.inbound.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class WmsOtherInboundSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long warehouseId;
    private Integer inboundType;
    private LocalDate inboundDate;
    private String remark;
    private List<WmsOtherInboundItemDTO> items;
}
