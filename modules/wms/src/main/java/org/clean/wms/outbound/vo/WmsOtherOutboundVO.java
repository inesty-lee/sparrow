package org.clean.wms.outbound.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.clean.wms.outbound.entity.WmsOtherOutboundDetail;

@Data
public class WmsOtherOutboundVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Long warehouseId;
    private Integer outboundType;
    private LocalDate outboundDate;
    private BigDecimal totalAmount;
    private Integer status;
    private String createUser;
    private String approveUser;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createTime;
    private List<WmsOtherOutboundDetail> details;
}
