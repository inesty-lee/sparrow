package org.clean.mes.bom.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MesBomMaterialDTO implements Serializable {
    
    private Long id;
    
    private Long materialId;
    
    private String materialName;
    
    private String materialSpec;
    
    private String unit;
    
    private BigDecimal quantity;
    
    private BigDecimal lossRate;
    
    private BigDecimal totalQuantity;
    
    private Integer sort;
}
