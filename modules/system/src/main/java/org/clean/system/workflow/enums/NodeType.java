package org.clean.system.workflow.enums;

/**
 * 流程节点类型（对应 scWorkflow 前端 type 值）
 */
public interface NodeType {
    int PROMOTER  = 0;  // 发起人
    int APPROVER  = 1;  // 审批人
    int SEND      = 2;  // 抄送人
    int CONDITION = 3;  // 条件（分支条件项）
    int BRANCH    = 4;  // 条件路由（分支容器）
}
