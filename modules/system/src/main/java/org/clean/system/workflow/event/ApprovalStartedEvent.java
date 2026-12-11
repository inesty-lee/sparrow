package org.clean.system.workflow.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 审批发起事件
 */
@Getter
public class ApprovalStartedEvent extends ApplicationEvent {

    private final Long instanceId;
    private final String bizType;
    private final Long bizId;

    public ApprovalStartedEvent(Object source, Long instanceId, String bizType, Long bizId) {
        super(source);
        this.instanceId = instanceId;
        this.bizType = bizType;
        this.bizId = bizId;
    }
}