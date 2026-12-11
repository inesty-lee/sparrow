package org.clean.system.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class InstanceQueryDTO {
    
    @Schema(description = "流程标题")
    private String title;
    
    @Schema(description = "业务类型")
    private String bizType;
    
    @Schema(description = "状态")
    private Integer status;
    
    @Schema(description = "申请人姓名")
    private String applicantName;
}
