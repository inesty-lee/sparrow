package org.clean.wms.outbound.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_other_outbound_detail")
public class WmsOtherOutboundDetail extends BaseEntityWithoutTenant<WmsOtherOutboundDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long outboundId;

    private Long productId;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private String remark;
}
