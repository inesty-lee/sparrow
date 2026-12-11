package org.clean.system.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.job.entity.SysJob;
import org.clean.system.job.entity.SysJobLog;
import org.clean.system.job.mapper.SysJobLogMapper;
import org.clean.system.job.mapper.SysJobMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 任务执行器：负责安全执行一次任务（进程内防重 + Redis 跨实例锁）并记录执行日志。
 *
 * <p>多实例部署时，Redis 锁保证同一任务同一时刻只有一个实例在跑；
 * 锁 TTL 为兜底——实例执行中途宕机时，锁最长保留 1 小时后自动释放。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysJobExecutor {

    private static final String LOCK_PREFIX = "job:lock:";
    private static final Duration LOCK_TTL = Duration.ofHours(1);
    private static final int RESULT_MAX = 500;
    private static final int ERROR_MAX = 2000;

    /** 进程内防重标记：jobId -> 是否执行中 */
    private final ConcurrentHashMap<Long, AtomicBoolean> runningFlags = new ConcurrentHashMap<>();

    private final SysJobMapper jobMapper;
    private final SysJobLogMapper jobLogMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ApplicationContext applicationContext;

    /**
     * 同步执行一次任务（定时调度与手动触发共用）。
     * 任务不存在或已停止时静默跳过。
     */
    public void run(Long jobId) {
        SysJob job = jobMapper.selectOneById(jobId);
        if (job == null || job.getStatus() == null || job.getStatus() != 1) {
            return;
        }
        AtomicBoolean running = runningFlags.computeIfAbsent(jobId, k -> new AtomicBoolean(false));
        if (!running.compareAndSet(false, true)) {
            log.warn("任务[{}]上一轮尚未结束，本轮跳过", job.getJobName());
            return;
        }

        Boolean locked = Boolean.FALSE;
        try {
            locked = stringRedisTemplate.opsForValue()
                    .setIfAbsent(LOCK_PREFIX + jobId, "1", LOCK_TTL);
        } catch (Exception e) {
            log.warn("任务[{}]获取 Redis 锁失败，退化为仅进程内防重", job.getJobName(), e);
            locked = Boolean.TRUE;
        }
        if (Boolean.FALSE.equals(locked)) {
            log.debug("任务[{}]其他实例执行中，本轮跳过", job.getJobName());
            running.set(false);
            return;
        }

        LocalDateTime startTime = LocalDateTime.now();
        long startMs = System.currentTimeMillis();
        SysJobLog jobLog = new SysJobLog();
        jobLog.setJobId(jobId);
        jobLog.setJobName(job.getJobName());
        jobLog.setHandlerName(job.getHandlerName());
        jobLog.setParam(job.getParam());
        jobLog.setStartTime(startTime);

        try {
            SysJobHandler handler = applicationContext.getBean(job.getHandlerName(), SysJobHandler.class);
            String result = handler.execute(job.getParam());
            jobLog.setStatus(1);
            jobLog.setResult(truncate(result == null ? "执行完成" : result, RESULT_MAX));
        } catch (Exception e) {
            log.error("任务[{}]执行失败", job.getJobName(), e);
            jobLog.setStatus(2);
            jobLog.setResult("执行失败");
            jobLog.setError(truncate(String.valueOf(e), ERROR_MAX));
        } finally {
            jobLog.setEndTime(LocalDateTime.now());
            jobLog.setDuration(System.currentTimeMillis() - startMs);
            try {
                jobLogMapper.insert(jobLog);
            } catch (Exception e) {
                log.error("任务[{}]执行日志写入失败", job.getJobName(), e);
            }
            if (Boolean.TRUE.equals(locked)) {
                try {
                    stringRedisTemplate.delete(LOCK_PREFIX + jobId);
                } catch (Exception e) {
                    log.warn("任务[{}]释放 Redis 锁失败", job.getJobName(), e);
                }
            }
            running.set(false);
        }
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
