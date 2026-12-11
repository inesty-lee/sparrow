package org.clean.system.workflow.job.handlers;

import lombok.RequiredArgsConstructor;
import org.clean.system.job.SysJobHandler;
import org.clean.system.workflow.job.WorkflowRemindJob;
import org.springframework.stereotype.Component;

/**
 * 审批超时自动处理任务处理器（按节点超时配置执行自动通过/自动拒绝）
 */
@Component("workflowAutoProcessHandler")
@RequiredArgsConstructor
public class WorkflowAutoProcessHandler implements SysJobHandler {

    private final WorkflowRemindJob workflowRemindJob;

    @Override
    public String desc() {
        return "审批超时自动处理：每小时扫描，按节点超时配置执行自动通过/自动拒绝";
    }

    @Override
    public String execute(String param) {
        workflowRemindJob.autoProcess();
        return "审批超时自动处理扫描完成";
    }
}
