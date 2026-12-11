package org.clean.system.workflow.listener;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.message.service.SysMessageService;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.entity.WfTask;
import org.clean.system.workflow.entity.WfTaskAssignee;
import org.clean.system.workflow.enums.AssigneeStatus;
import org.clean.system.workflow.enums.InstanceStatus;
import org.clean.system.workflow.enums.TaskStatus;
import org.clean.system.workflow.event.ApprovalCompleteEvent;
import org.clean.system.workflow.event.ApprovalStartedEvent;
import org.clean.system.workflow.mapper.WfInstanceMapper;
import org.clean.system.workflow.mapper.WfTaskAssigneeMapper;
import org.clean.system.workflow.mapper.WfTaskMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Comparator;
import java.util.List;

/**
 * 审批流消息通知：
 * 1. 流程发起 -> 通知当前节点审批人"有待办"
 * 2. 流程完结 -> 通知申请人审批结果
 *
 * 说明：监听器运行在 taskExecutor 异步线程池，租户上下文由
 * TenantContextTaskDecorator 自动传递；消息写入依赖租户上下文。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowNotificationListener {

    private final WfInstanceMapper instanceMapper;
    private final WfTaskMapper taskMapper;
    private final WfTaskAssigneeMapper taskAssigneeMapper;
    private final SysMessageService messageService;

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onStarted(ApprovalStartedEvent event) {
        try {
            WfInstance instance = instanceMapper.selectOneById(event.getInstanceId());
            if (instance == null) {
                return;
            }
            // 当前待处理任务的全部审批人
            List<WfTask> tasks = taskMapper.selectListByQuery(QueryWrapper.create()
                    .where(WfTask::getInstanceId).eq(instance.getId())
                    .and(WfTask::getStatus).eq(TaskStatus.PENDING));
            if (tasks.isEmpty()) {
                return;
            }
            Long currentTaskId = tasks.stream()
                    .min(Comparator.comparing(WfTask::getId))
                    .orElse(tasks.get(0)).getId();
            List<Long> assigneeIds = taskAssigneeMapper.selectListByQuery(QueryWrapper.create()
                            .where(WfTaskAssignee::getTaskId).eq(currentTaskId)
                            .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING))
                    .stream().map(WfTaskAssignee::getUserId).distinct().toList();
            if (assigneeIds.isEmpty()) {
                return;
            }
            messageService.sendToUsers(assigneeIds,
                    "您有新的审批待处理",
                    "《" + instance.getTitle() + "》已提交审批，请及时处理。");
            log.info("审批发起通知已发送：instanceId={}, 通知人数={}", instance.getId(), assigneeIds.size());
        } catch (Exception e) {
            log.error("审批发起通知失败：instanceId={}", event.getInstanceId(), e);
        }
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCompleted(ApprovalCompleteEvent event) {
        try {
            WfInstance instance = instanceMapper.selectOneById(event.getInstanceId());
            if (instance == null || instance.getApplicantId() == null) {
                return;
            }
            String result = InstanceStatus.APPROVED.equals(event.getStatus()) ? "已通过" : "未通过";
            messageService.sendToUser(instance.getApplicantId(),
                    "您的审批申请" + result,
                    "您提交的《" + instance.getTitle() + "》" + result + "，请查看详情。");
            log.info("审批结果通知已发送：instanceId={}, 申请人={}", instance.getId(), instance.getApplicantId());
        } catch (Exception e) {
            log.error("审批结果通知失败：instanceId={}", event.getInstanceId(), e);
        }
    }
}
