package org.clean.mes.workorder.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MesWorkOrderSaveDTO implements Serializable {
    
    private Long id;
    
    private String orderName;
    
    private Long productId;
    
    private String productName;
    
    private String productSpec;
    
    private Long bomId;
    
    private BigDecimal planQuantity;
    
    private LocalDate planStartDate;
    
    private LocalDate planEndDate;
    
    private Integer priority;
    
    private Long workStationId;
    
    private String workStationName;
    
    private String remark;
}
