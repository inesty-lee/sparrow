package org.clean.system.workflow.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 驳回后重新发起事件。
 *
 * <p>重新发起会创建新的流程实例，业务模块（如 CMS）应监听本事件，
 * 把自己表上的 instanceId 指针更新到新实例，否则审批进度查询会指向旧的已驳回实例。
 */
@Getter
public class ApprovalResubmitEvent extends ApplicationEvent {

    private final Long originalInstanceId;
    private final Long newInstanceId;
    private final String bizType;
    private final Long bizId;

    public ApprovalResubmitEvent(Object source, Long originalInstanceId, Long newInstanceId,
                                 String bizType, Long bizId) {
        super(source);
        this.originalInstanceId = originalInstanceId;
        this.newInstanceId = newInstanceId;
        this.bizType = bizType;
        this.bizId = bizId;
    }
}
