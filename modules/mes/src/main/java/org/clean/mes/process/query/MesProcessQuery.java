package org.clean.mes.process.query;

import lombok.Data;

@Data
public class MesProcessQuery {
    
    private String processName;
    
    private String processType;
    
    private Integer status;
}
