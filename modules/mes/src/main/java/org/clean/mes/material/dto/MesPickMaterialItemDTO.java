package org.clean.mes.material.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MesPickMaterialItemDTO implements Serializable {
    
    private Long materialId;
    
    private String materialName;
    
    private String spec;
    
    private String unit;
    
    private BigDecimal planQuantity;
    
    private BigDecimal actualQuantity;
    
    private String remark;
}
