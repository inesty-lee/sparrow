package org.clean.mes.material.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class MesPickMaterialSaveDTO implements Serializable {
    
    private Long id;
    
    private Long workOrderId;
    
    private String workOrderNo;
    
    private Long warehouseId;
    
    private String warehouseName;
    
    private String picker;
    
    private String remark;
    
    private List<MesPickMaterialItemDTO> items;
}
