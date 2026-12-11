package org.clean.mes.bom.query;

import lombok.Data;

@Data
public class MesBomQuery {
    
    private String bomCode;
    
    private String bomName;
    
    private Long productId;
    
    private Integer status;
}
