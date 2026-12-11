package org.clean.mes.finished.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MesFinishedSaveDTO implements Serializable {
    
    private Long workOrderId;
    
    private String workOrderNo;
    
    private Long productId;
    
    private String productName;
    
    private String productSpec;
    
    private String unit;
    
    private Long warehouseId;
    
    private String warehouseName;
    
    private BigDecimal quantity;
    
    private BigDecimal qualifiedQuantity;
    
    private BigDecimal rejectQuantity;
    
    private String handler;
    
    private String remark;
}
