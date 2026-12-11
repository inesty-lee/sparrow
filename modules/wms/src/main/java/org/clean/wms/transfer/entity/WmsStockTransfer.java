package org.clean.wms.transfer.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_transfer")
public class WmsStockTransfer extends BaseEntity<WmsStockTransfer> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String transferNo;

    private Long fromWarehouseId;

    private Long toWarehouseId;

    private LocalDate transferDate;

    private Integer status;

    private String createUser;

    private String approveUser;

    private java.time.LocalDateTime approveTime;

    private String remark;
}
