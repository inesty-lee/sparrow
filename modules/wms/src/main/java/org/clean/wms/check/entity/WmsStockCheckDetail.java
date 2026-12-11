package org.clean.wms.check.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_check_detail")
public class WmsStockCheckDetail extends BaseEntityWithoutTenant<WmsStockCheckDetail> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long checkId;

    private Long productId;

    private Long warehouseId;

    private BigDecimal systemQuantity;

    private BigDecimal actualQuantity;

    private BigDecimal differenceQuantity;

    private String remark;
}
