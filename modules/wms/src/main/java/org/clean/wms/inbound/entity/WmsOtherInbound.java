package org.clean.wms.inbound.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_other_inbound")
public class WmsOtherInbound extends BaseEntity<WmsOtherInbound> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String orderNo;

    private Long warehouseId;

    private Integer inboundType;

    private LocalDate inboundDate;

    private BigDecimal totalAmount;

    private Integer status;

    private String createUser;

    private String approveUser;

    private java.time.LocalDateTime approveTime;

    private String remark;
}
