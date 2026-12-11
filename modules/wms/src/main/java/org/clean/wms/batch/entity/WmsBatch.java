package org.clean.wms.batch.entity;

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
@Table(value = "wms_batch")
public class WmsBatch extends BaseEntity<WmsBatch> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String batchNo;

    private Long productId;

    private Long warehouseId;

    private Long locationId;

    private BigDecimal quantity;

    private LocalDate productionDate;

    private LocalDate expiryDate;

    private Integer status;

    private String remark;
}
