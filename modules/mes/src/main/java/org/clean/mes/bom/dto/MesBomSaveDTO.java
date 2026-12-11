package org.clean.mes.bom.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class MesBomSaveDTO implements Serializable {
    
    private Long id;
    
    private String bomCode;
    
    private String bomName;
    
    private Long productId;
    
    private String productName;
    
    private String productSpec;
    
    private String unit;
    
    private BigDecimal quantity;
    
    private BigDecimal lossRate;
    
    private Integer status;
    
    private String remark;
    
    private List<MesBomMaterialDTO> materials;
}
