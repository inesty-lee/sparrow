package org.clean.system.workflow.job.handlers;

import lombok.RequiredArgsConstructor;
import org.clean.system.job.SysJobHandler;
import org.clean.system.workflow.job.WorkflowRemindJob;
import org.springframework.stereotype.Component;

/**
 * 审批超时提醒任务处理器
 */
@Component("workflowRemindHandler")
@RequiredArgsConstructor
public class WorkflowRemindHandler implements SysJobHandler {

    private final WorkflowRemindJob workflowRemindJob;

    @Override
    public String desc() {
        return "审批超时提醒：每日 9 点提醒滞留的待办审批";
    }

    @Override
    public String execute(String param) {
        workflowRemindJob.remind();
        return "审批超时提醒已发送";
    }
}
