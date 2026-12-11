package org.clean.mes.material.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MesMaterialSaveDTO implements Serializable {
    
    private Long id;
    
    private String materialCode;
    
    private String materialName;
    
    private String materialType;
    
    private String spec;
    
    private String unit;
    
    private BigDecimal minStock;
    
    private BigDecimal maxStock;
    
    private Integer status;
    
    private String remark;
}
