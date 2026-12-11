package org.clean.wms.inbound.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.clean.wms.inbound.entity.WmsOtherInboundDetail;

@Data
public class WmsOtherInboundVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Long warehouseId;
    private Integer inboundType;
    private LocalDate inboundDate;
    private BigDecimal totalAmount;
    private Integer status;
    private String createUser;
    private String approveUser;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createTime;
    private List<WmsOtherInboundDetail> details;
}
