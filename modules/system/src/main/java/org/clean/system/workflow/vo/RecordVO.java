package org.clean.system.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecordVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "节点名称")
    private String nodeName;

    @Schema(description = "审批人ID")
    private Long approverId;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批动作：1-通过，2-拒绝，3-回退，4-转交")
    private Integer action;

    @Schema(description = "审批动作描述")
    private String actionDesc;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "转交目标用户姓名")
    private String transferToName;

    @Schema(description = "审批时间")
    private LocalDateTime createTime;
}
