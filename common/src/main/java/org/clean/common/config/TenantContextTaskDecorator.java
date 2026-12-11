package org.clean.common.config;

import org.clean.common.secure.TenantContextHolder;
import org.springframework.core.task.TaskDecorator;

/**
 * 异步线程池的租户上下文传递装饰器
 *
 * 原理：decorate() 在【提交方线程】执行，此刻上下文完整，先做快照；
 * 任务在池线程执行前回放快照，执行后清理，避免池线程复用时上下文残留。
 *
 * 仅传播 TenantContextHolder（登录用户来自 Sa-Token 会话，异步线程无法回放，
 * TenantIdFactory 会优先使用 TenantContextHolder，因此 DB 租户过滤不受影响）。
 */
public class TenantContextTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable task) {
        Long tenantId = TenantContextHolder.getTenantId();
        String tenantCode = TenantContextHolder.getTenantCode();
        boolean ignoreTenant = TenantContextHolder.isIgnoreTenant();

        return () -> {
            // 记录执行线程的旧值：配合 CallerRunsPolicy（队列满时任务退回提交方线程同步执行），
            // 此时执行线程就是提交方线程，结束后要恢复其上下文而不是清除
            Long prevTenantId = TenantContextHolder.getTenantId();
            String prevTenantCode = TenantContextHolder.getTenantCode();
            boolean prevIgnoreTenant = TenantContextHolder.isIgnoreTenant();
            try {
                TenantContextHolder.setTenantId(tenantId);
                TenantContextHolder.setTenantCode(tenantCode);
                TenantContextHolder.setIgnoreTenant(ignoreTenant);
                task.run();
            } finally {
                if (prevTenantId != null || prevTenantCode != null || prevIgnoreTenant) {
                    TenantContextHolder.setTenantId(prevTenantId);
                    TenantContextHolder.setTenantCode(prevTenantCode);
                    TenantContextHolder.setIgnoreTenant(prevIgnoreTenant);
                } else {
                    TenantContextHolder.clear();
                }
            }
        };
    }
}
