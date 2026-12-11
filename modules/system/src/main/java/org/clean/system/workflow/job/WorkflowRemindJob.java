package org.clean.system.workflow.job;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.message.service.SysMessageService;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.entity.WfTask;
import org.clean.system.workflow.entity.WfTaskAssignee;
import org.clean.system.workflow.enums.AssigneeStatus;
import org.clean.system.workflow.enums.InstanceStatus;
import org.clean.system.workflow.enums.TaskStatus;
import org.clean.system.workflow.mapper.WfInstanceMapper;
import org.clean.system.workflow.mapper.WfTaskAssigneeMapper;
import org.clean.system.workflow.mapper.WfTaskMapper;
import org.clean.system.workflow.service.WfInstanceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 审批超时处理：
 * 1. 每日提醒：滞留超时的待办任务给审批人发站内消息
 * 2. 每小时自动处理：流程设计器审批人节点启用了"超时自动审批"的，
 *    到期后按节点配置执行自动通过/自动拒绝
 *
 * <p>多租户说明：定时任务无登录上下文，扫描时临时忽略租户过滤，
 * 发送消息/推进流程时按实例归属租户逐条恢复上下文。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowRemindJob {

    private final WfTaskMapper taskMapper;
    private final WfTaskAssigneeMapper taskAssigneeMapper;
    private final WfInstanceMapper instanceMapper;
    private final SysMessageService messageService;
    private final WfInstanceService instanceService;

    /** 是否启用超时提醒 */
    @Value("${wf.remind.enabled:true}")
    private boolean enabled;

    /** 待办滞留多少小时后开始提醒 */
    @Value("${wf.remind.hours:24}")
    private int remindHours;

    /** 是否启用超时自动处理（按节点配置） */
    @Value("${wf.timeout.enabled:true}")
    private boolean timeoutEnabled;

    public void remind() {
        if (!enabled) {
            return;
        }
        LocalDateTime deadline = LocalDateTime.now().minusHours(remindHours);
        TenantContextHolder.executeWithoutTenantFilter(() -> {
            List<WfTask> staleTasks = taskMapper.selectListByQuery(QueryWrapper.create()
                    .where(WfTask::getStatus).eq(TaskStatus.PENDING)
                    .and(WfTask::getCreateTime).le(deadline));
            if (staleTasks.isEmpty()) {
                return;
            }
            int reminded = 0;
            for (WfTask task : staleTasks) {
                reminded += remindTask(task);
            }
            log.info("审批超时提醒完成：滞留任务 {} 个，发送提醒 {} 条", staleTasks.size(), reminded);
        });
    }

    private int remindTask(WfTask task) {
        WfInstance instance = instanceMapper.selectOneById(task.getInstanceId());
        // 实例已完结/作废的滞留任务不再提醒
        if (instance == null || !InstanceStatus.PENDING.equals(instance.getStatus())) {
            return 0;
        }
        List<Long> assigneeIds = taskAssigneeMapper.selectListByQuery(QueryWrapper.create()
                        .where(WfTaskAssignee::getTaskId).eq(task.getId())
                        .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING))
                .stream().map(WfTaskAssignee::getUserId).filter(Objects::nonNull).distinct().toList();
        if (assigneeIds.isEmpty()) {
            return 0;
        }
        TenantContextHolder.executeWithTenant(instance.getTenantId(), () ->
                messageService.sendToUsers(assigneeIds,
                        "审批待办提醒",
                        "《" + instance.getTitle() + "》已滞留超过 " + remindHours + " 小时，请尽快处理。"));
        return assigneeIds.size();
    }

    /**
     * 每小时扫描：对启用了"超时自动审批"的节点执行自动通过/自动拒绝。
     * 粗筛创建超过 1 小时的待处理任务，精确到期判断在服务内按节点配置执行。
     */
    public void autoProcess() {
        if (!timeoutEnabled) {
            return;
        }
        TenantContextHolder.executeWithoutTenantFilter(() -> {
            LocalDateTime floor = LocalDateTime.now().minusHours(1);
            List<WfTask> tasks = taskMapper.selectListByQuery(QueryWrapper.create()
                    .where(WfTask::getStatus).eq(TaskStatus.PENDING)
                    .and(WfTask::getCreateTime).le(floor));
            int candidates = 0;
            for (WfTask task : tasks) {
                WfInstance instance = instanceMapper.selectOneById(task.getInstanceId());
                if (instance == null || !InstanceStatus.PENDING.equals(instance.getStatus())) {
                    continue;
                }
                candidates++;
                TenantContextHolder.executeWithTenant(instance.getTenantId(), () ->
                        instanceService.autoProcessOverdueTask(task.getId()));
            }
            if (candidates > 0) {
                log.info("超时自动处理扫描完成：候选任务 {} 个", candidates);
            }
        });
    }
}
