package org.clean.mes.workorder.query;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MesWorkOrderQuery {
    
    private String orderNo;
    
    private String orderName;
    
    private Long productId;
    
    private Integer status;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
}
