package org.clean.mes.process.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MesProcessSaveDTO implements Serializable {
    
    private Long id;
    
    private String processCode;
    
    private String processName;
    
    private String processType;
    
    private Integer workStation;
    
    private Integer duration;
    
    private Integer sort;
    
    private Integer status;
    
    private String remark;
}
