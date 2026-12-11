package org.clean.system.workflow.event;

import lombok.Getter;
import org.clean.system.workflow.enums.InstanceStatus;
import org.springframework.context.ApplicationEvent;

/**
 * 审批完成事件
 */
@Getter
public class ApprovalCompleteEvent extends ApplicationEvent {

    private final String bizType;
    private final Long bizId;
    private final InstanceStatus status;
    private final Long instanceId;
    /** 租户ID：审批完成回调通常在 @Async 异步线程执行，需显式携带租户上下文 */
    private final Long tenantId;

    public ApprovalCompleteEvent(Object source, Long instanceId, String bizType, Long bizId, InstanceStatus status, Long tenantId) {
        super(source);
        this.instanceId = instanceId;
        this.bizType = bizType;
        this.bizId = bizId;
        this.status = status;
        this.tenantId = tenantId;
    }

    public boolean isApproved() {
        return InstanceStatus.APPROVED == status;
    }

    public boolean isRejected() {
        return InstanceStatus.REJECTED == status;
    }

    public boolean isCancelled() {
        return InstanceStatus.CANCELLED == status;
    }
}
