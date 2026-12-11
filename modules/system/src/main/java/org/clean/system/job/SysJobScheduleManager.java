package org.clean.system.job;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.job.entity.SysJob;
import org.clean.system.job.mapper.SysJobMapper;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * 定时任务调度管理器：维护 sys_job 中启用状态任务与 Spring 调度器的映射。
 *
 * <p>启动时注册全部启用任务；页面修改 cron/启停后调用 {@link #reschedule(Long)}
 * 即时生效，无需重启应用。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysJobScheduleManager {

    private final SysJobMapper jobMapper;
    private final SysJobExecutor jobExecutor;

    private ThreadPoolTaskScheduler scheduler;
    /** jobId -> 调度句柄 */
    private final Map<Long, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(4);
        scheduler.setThreadNamePrefix("sys-job-");
        scheduler.setWaitForTasksToCompleteOnShutdown(false);
        scheduler.initialize();
    }

    /**
     * 应用启动完成后注册全部启用状态的任务（此时 Flyway 已完成迁移）
     */
    @EventListener(ApplicationReadyEvent.class)
    public void startAll() {
        List<SysJob> jobs = jobMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .where(SysJob::getStatus).eq(1));
        for (SysJob job : jobs) {
            schedule(job.getId(), job.getCron());
        }
        log.info("定时任务注册完成：{} 个", futures.size());
    }

    /**
     * 注册/重注册任务（按数据库最新配置）
     */
    public void reschedule(Long jobId) {
        cancel(jobId);
        SysJob job = jobMapper.selectOneById(jobId);
        if (job == null || job.getStatus() == null || job.getStatus() != 1) {
            return;
        }
        schedule(jobId, job.getCron());
    }

    /**
     * 停止任务调度
     */
    public void cancel(Long jobId) {
        ScheduledFuture<?> future = futures.remove(jobId);
        if (future != null) {
            future.cancel(false);
        }
    }

    private void schedule(Long jobId, String cron) {
        try {
            // 先校验表达式合法性，同时确保 CronTrigger 能解析
            CronExpression.parse(cron);
            Runnable runnable = () -> jobExecutor.run(jobId);
            ScheduledFuture<?> future = scheduler.schedule(runnable, new CronTrigger(cron));
            futures.put(jobId, future);
            log.info("定时任务[{}]已注册：cron={}", jobId, cron);
        } catch (Exception e) {
            log.error("定时任务[{}]注册失败，cron={}", jobId, cron, e);
        }
    }

    /**
     * 手动异步触发一次（不受 cron 影响）
     */
    public void triggerOnce(Long jobId) {
        scheduler.execute(() -> jobExecutor.run(jobId));
    }
}
