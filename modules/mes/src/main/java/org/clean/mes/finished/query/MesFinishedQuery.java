package org.clean.mes.finished.query;

import lombok.Data;

@Data
public class MesFinishedQuery {
    
    private String recordNo;
    
    private String workOrderNo;
    
    private Long productId;
    
    private Integer status;
}
