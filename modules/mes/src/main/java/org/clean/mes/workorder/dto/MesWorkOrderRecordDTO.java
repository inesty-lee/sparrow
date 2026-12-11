package org.clean.mes.workorder.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MesWorkOrderRecordDTO implements Serializable {
    
    private Long workOrderId;
    
    private Integer recordType;
    
    private BigDecimal quantity;
    
    private BigDecimal qualifiedQuantity;
    
    private BigDecimal rejectQuantity;
    
    private String rejectReason;
    
    private Long workStationId;
    
    private String workStationName;
    
    private String operator;
    
    private String remark;
}
