package org.clean.system.task.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.task.service.SysTaskService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 任务事件监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventListener {

    private final SysTaskService taskService;

    /**
     * 监听任务创建事件
     */
    @Async
    @EventListener
    public void onTaskCreate(TaskCreateEvent event) {
        log.info("收到任务创建事件: bizType={}, bizId={}", event.getBizType(), event.getBizId());
        taskService.createApprovalTask(
            event.getTaskName(),
            event.getAssigneeId(),
            event.getBizType(),
            event.getBizId(),
            event.getActionUrl()
        );
    }

    /**
     * 监听任务完成事件
     */
    @Async
    @EventListener
    public void onTaskComplete(TaskCompleteEvent event) {
        log.info("收到任务完成事件: bizType={}, bizId={}", event.getBizType(), event.getBizId());
        taskService.completeApprovalTask(event.getBizType(), event.getBizId());
    }
}
