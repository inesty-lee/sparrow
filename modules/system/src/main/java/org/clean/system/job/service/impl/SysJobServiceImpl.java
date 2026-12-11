package org.clean.system.job.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.job.SysJobScheduleManager;
import org.clean.system.job.SysJobHandler;
import org.clean.system.job.entity.SysJob;
import org.clean.system.job.entity.SysJobLog;
import org.clean.system.job.mapper.SysJobLogMapper;
import org.clean.system.job.mapper.SysJobMapper;
import org.clean.system.job.service.SysJobService;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysJobServiceImpl implements SysJobService {

    private final SysJobMapper jobMapper;
    private final SysJobLogMapper jobLogMapper;
    private final SysJobScheduleManager scheduleManager;
    private final ApplicationContext applicationContext;

    @Override
    public Page<SysJob> page(Page<SysJob> page, String jobName) {
        QueryWrapper wrapper = QueryWrapper.create().orderBy(SysJob::getId, true);
        if (jobName != null && !jobName.isBlank()) {
            wrapper.and(SysJob::getJobName).like(jobName);
        }
        Page<SysJob> result = jobMapper.paginate(page, wrapper);
        result.getRecords().forEach(this::fillNextFireTime);
        return result;
    }

    /** 计算下次执行时间（cron 非法时给出提示） */
    private void fillNextFireTime(SysJob job) {
        try {
            LocalDateTime next = CronExpression.parse(job.getCron()).next(LocalDateTime.now());
            job.setNextFireTime(next.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } catch (Exception e) {
            job.setNextFireTime("无效 cron");
        }
    }

    @Override
    public List<Map<String, String>> handlers() {
        List<Map<String, String>> list = new ArrayList<>();
        applicationContext.getBeansOfType(SysJobHandler.class).forEach((name, handler) ->
                list.add(Map.of("value", name, "name", handler.desc())));
        return list;
    }

    private void validate(SysJob job) {
        if (job.getJobName() == null || job.getJobName().isBlank()) {
            throw new BusinessException("请输入任务名称");
        }
        if (job.getCron() == null || job.getCron().isBlank()) {
            throw new BusinessException("请输入 cron 表达式");
        }
        try {
            CronExpression.parse(job.getCron());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("cron 表达式不合法：" + e.getMessage());
        }
        if (job.getHandlerName() == null || job.getHandlerName().isBlank()
                || !applicationContext.containsBean(job.getHandlerName())
                || !(applicationContext.getBean(job.getHandlerName()) instanceof SysJobHandler)) {
            throw new BusinessException("任务处理器不存在或未实现 SysJobHandler：" + job.getHandlerName());
        }
    }

    @Override
    public void save(SysJob job) {
        validate(job);
        job.setStatus(0); // 新增默认停止，由用户手动启用
        jobMapper.insert(job);
        log.info("新增定时任务：{} ({})", job.getJobName(), job.getCron());
    }

    @Override
    public void update(SysJob job) {
        SysJob exist = jobMapper.selectOneById(job.getId());
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        validate(job);
        exist.setJobName(job.getJobName());
        exist.setHandlerName(job.getHandlerName());
        exist.setParam(job.getParam());
        exist.setCron(job.getCron());
        exist.setRemark(job.getRemark());
        jobMapper.update(exist);
        // 运行中的任务按新 cron 即时重调度
        if (exist.getStatus() != null && exist.getStatus() == 1) {
            scheduleManager.reschedule(exist.getId());
        }
        log.info("修改定时任务：{}", exist.getJobName());
    }

    @Override
    public void delete(Long id) {
        SysJob exist = jobMapper.selectOneById(id);
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        scheduleManager.cancel(id);
        jobMapper.deleteById(id);
        log.info("删除定时任务：{}", exist.getJobName());
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        SysJob exist = jobMapper.selectOneById(id);
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        exist.setStatus(status);
        jobMapper.update(exist);
        if (status != null && status == 1) {
            validate(exist);
            scheduleManager.reschedule(id);
            log.info("启用定时任务：{}", exist.getJobName());
        } else {
            scheduleManager.cancel(id);
            log.info("停止定时任务：{}", exist.getJobName());
        }
    }

    @Override
    public void runOnce(Long id) {
        SysJob exist = jobMapper.selectOneById(id);
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        scheduleManager.triggerOnce(id);
        log.info("手动触发定时任务：{}", exist.getJobName());
    }

    @Override
    public Page<SysJobLog> logs(Page<SysJobLog> page, Long jobId) {
        QueryWrapper wrapper = QueryWrapper.create().orderBy(SysJobLog::getStartTime, false);
        if (jobId != null) {
            wrapper.where(SysJobLog::getJobId).eq(jobId);
        }
        return jobLogMapper.paginate(page, wrapper);
    }
}
