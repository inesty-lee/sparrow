package org.clean.wms.transfer.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_transfer_detail")
public class WmsStockTransferDetail extends BaseEntityWithoutTenant<WmsStockTransferDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long transferId;

    private Long productId;

    private BigDecimal quantity;

    private String remark;
}
