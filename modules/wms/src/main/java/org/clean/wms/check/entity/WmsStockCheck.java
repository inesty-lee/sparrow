package org.clean.wms.check.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_stock_check")
public class WmsStockCheck extends BaseEntity<WmsStockCheck> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String checkNo;

    private Long warehouseId;

    private LocalDate checkDate;

    private Integer checkType;

    private Integer status;

    private String createUser;

    private String approveUser;

    private java.time.LocalDateTime approveTime;

    private String remark;
}
