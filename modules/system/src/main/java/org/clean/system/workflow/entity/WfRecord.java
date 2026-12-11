package org.clean.system.workflow.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("wf_record")
public class WfRecord extends BaseEntity<WfRecord> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "实例ID")
    private Long instanceId;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "节点ID")
    private String nodeId;

    @Schema(description = "节点名称")
    private String nodeName;

    @Schema(description = "审批人ID")
    private Long approverId;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批动作：1-通过，2-拒绝，3-回退，4-转交")
    private Integer action;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "转交目标用户ID")
    private Long transferToId;

    @Schema(description = "转交目标用户姓名")
    private String transferToName;
}
