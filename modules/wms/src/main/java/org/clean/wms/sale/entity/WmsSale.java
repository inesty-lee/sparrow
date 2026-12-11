package org.clean.wms.sale.entity;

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
@Table(value = "wms_sale")
public class WmsSale extends BaseEntity<WmsSale> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String orderNo;

    private Long customerId;

    private String customerName;

    private String customerPhone;

    private String customerAddress;

    private Long warehouseId;

    private LocalDate orderDate;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal paidAmount;

    private Integer status;

    private String createUser;

    private String approveUser;

    private java.time.LocalDateTime approveTime;
}
