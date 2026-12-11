package org.clean.system.task.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 任务完成事件
 */
@Getter
public class TaskCompleteEvent extends ApplicationEvent {

    private final String bizType;
    private final Long bizId;

    public TaskCompleteEvent(Object source, String bizType, Long bizId) {
        super(source);
        this.bizType = bizType;
        this.bizId = bizId;
    }
}
