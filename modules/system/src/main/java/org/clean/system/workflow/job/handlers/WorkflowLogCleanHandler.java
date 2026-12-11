package org.clean.system.workflow.job.handlers;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.job.SysJobHandler;
import org.clean.system.job.entity.SysJobLog;
import org.clean.system.job.mapper.SysJobLogMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 审批日志清理任务处理器（demo）。
 *
 * <p>演示 sys_job.param 的用法：任务配置的 param 传"保留天数"，
 * 如填 90 表示删除 90 天前的执行日志；param 留空时默认保留 90 天。
 */
@Slf4j
@Component("workflowLogCleanHandler")
@RequiredArgsConstructor
public class WorkflowLogCleanHandler implements SysJobHandler {

    private static final int DEFAULT_KEEP_DAYS = 90;

    private final SysJobLogMapper jobLogMapper;

    @Override
    public String desc() {
        return "审批日志清理：删除指定天数前的执行日志（param 传保留天数，默认 90）";
    }

    @Override
    public String execute(String param) throws Exception {
        int keepDays = DEFAULT_KEEP_DAYS;
        if (param != null && !param.isBlank()) {
            try {
                keepDays = Integer.parseInt(param.trim());
            } catch (NumberFormatException e) {
                throw new BusinessException("任务参数必须是保留天数（数字），当前值：" + param);
            }
            if (keepDays < 7) {
                throw new BusinessException("保留天数不能少于 7 天");
            }
        }

        LocalDateTime deadline = LocalDateTime.now().minusDays(keepDays);
        int deleted = jobLogMapper.deleteByQuery(QueryWrapper.create()
                .where(SysJobLog::getStartTime).le(deadline));

        String result = "已清理 " + deadline.toLocalDate() + " 之前的执行日志 " + deleted + " 条";
        log.info("审批日志清理完成：{}", result);
        return result;
    }
}
