package org.clean.wms.inbound.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_other_inbound_detail")
public class WmsOtherInboundDetail extends BaseEntityWithoutTenant<WmsOtherInboundDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long inboundId;

    private Long productId;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal amount;

    private String remark;
}
