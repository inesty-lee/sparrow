package org.clean.wms.outbound.entity;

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
@Table(value = "wms_other_outbound")
public class WmsOtherOutbound extends BaseEntity<WmsOtherOutbound> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String orderNo;

    private Long warehouseId;

    private Integer outboundType;

    private LocalDate outboundDate;

    private BigDecimal totalAmount;

    private Integer status;

    private String createUser;

    private String approveUser;

    private java.time.LocalDateTime approveTime;

    private String remark;
}
