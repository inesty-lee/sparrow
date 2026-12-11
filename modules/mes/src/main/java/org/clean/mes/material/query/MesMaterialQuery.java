package org.clean.mes.material.query;

import lombok.Data;

@Data
public class MesMaterialQuery {
    
    private String materialCode;
    
    private String materialName;
    
    private String materialType;
    
    private Integer status;
}
