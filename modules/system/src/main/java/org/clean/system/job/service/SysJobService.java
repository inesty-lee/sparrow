package org.clean.system.job.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.job.entity.SysJob;
import org.clean.system.job.entity.SysJobLog;

import java.util.List;
import java.util.Map;

/**
 * 定时任务管理服务
 */
public interface SysJobService {

    /** 分页查询任务（含下次执行时间） */
    Page<SysJob> page(Page<SysJob> page, String jobName);

    /** 全部处理器（任务配置下拉） */
    List<Map<String, String>> handlers();

    /** 新增任务（默认停止状态，需手动启用） */
    void save(SysJob job);

    /** 修改任务（运行中任务改 cron 后即时生效） */
    void update(SysJob job);

    /** 删除任务（同时停止调度） */
    void delete(Long id);

    /** 启用/停止任务 */
    void changeStatus(Long id, Integer status);

    /** 手动执行一次（异步） */
    void runOnce(Long id);

    /** 任务执行日志分页 */
    Page<SysJobLog> logs(Page<SysJobLog> page, Long jobId);
}
