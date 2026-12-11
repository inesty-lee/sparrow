package org.clean.system.task.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 任务创建事件（业务模块发布，任务中心监听）
 */
@Getter
public class TaskCreateEvent extends ApplicationEvent {

    /**
     * 任务名称
     */
    private final String taskName;

    /**
     * 指派给谁处理
     */
    private final Long assigneeId;

    /**
     * 业务类型
     */
    private final String bizType;

    /**
     * 业务ID
     */
    private final Long bizId;

    /**
     * 操作链接
     */
    private final String actionUrl;

    public TaskCreateEvent(Object source, String taskName, Long assigneeId, 
                           String bizType, Long bizId, String actionUrl) {
        super(source);
        this.taskName = taskName;
        this.assigneeId = assigneeId;
        this.bizType = bizType;
        this.bizId = bizId;
        this.actionUrl = actionUrl;
    }
}
