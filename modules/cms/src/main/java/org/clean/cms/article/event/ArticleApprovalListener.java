package org.clean.cms.article.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.article.service.ArticleService;
import org.clean.system.workflow.event.ApprovalCompleteEvent;
import org.clean.system.workflow.event.ApprovalResubmitEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 审批完成事件监听器 - 处理文章发布审批结果
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleApprovalListener {

    private final ArticleService articleService;

    @Async
    @EventListener
    public void onApprovalComplete(ApprovalCompleteEvent event) {
        // 只处理文章发布审批
        if (!"article_publish".equals(event.getBizType())) {
            return;
        }

        log.info("收到文章审批完成事件：bizId={}, status={}", event.getBizId(), event.getStatus());

        if (event.isApproved()) {
            articleService.onApprovalPassed(event.getBizId());
        } else if (event.isRejected()) {
            articleService.onApprovalRejected(event.getBizId());
        } else if (event.isCancelled()) {
            articleService.onApprovalCancelled(event.getBizId());
        }
    }

    /**
     * 驳回后重新发起：把文章的 instanceId 指针更新到新实例，
     * 否则文章详情查询审批进度会指向旧的已驳回实例。
     * 与 resubmit 同事务同步执行，保证两边原子生效。
     */
    @EventListener
    public void onApprovalResubmit(ApprovalResubmitEvent event) {
        if (!"article_publish".equals(event.getBizType())) {
            return;
        }
        articleService.updateInstanceId(event.getBizId(), event.getNewInstanceId());
    }
}
