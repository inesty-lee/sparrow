package org.clean.wms.outbound.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class WmsOtherOutboundSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long warehouseId;
    private Integer outboundType;
    private LocalDate outboundDate;
    private String remark;
    private List<WmsOtherOutboundItemDTO> items;
}
