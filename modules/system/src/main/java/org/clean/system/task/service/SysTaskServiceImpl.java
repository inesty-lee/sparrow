package org.clean.system.task.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.task.entity.SysTask;
import org.clean.system.task.enums.TaskStateEnum;
import org.clean.system.task.enums.TaskTypeEnum;
import org.clean.system.task.mapper.SysTaskMapper;
import org.clean.system.task.query.TaskPageQuery;
import org.clean.system.task.vo.TaskVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.mybatisflex.core.query.QueryMethods.column;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysTaskServiceImpl implements SysTaskService {

    private final SysTaskMapper taskMapper;

    @Override
    public Page<TaskVO> pageMyTasks(Page<SysTask> page, TaskPageQuery query) {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(column("user_id").eq(userId).or(column("assignee_id").eq(userId)));

        if (query.getTaskName() != null && !query.getTaskName().isEmpty()) {
            wrapper.and(SysTask::getTaskName).like(query.getTaskName());
        }
        if (query.getTaskType() != null) {
            wrapper.and(SysTask::getTaskType).eq(query.getTaskType());
        }
        if (query.getState() != null) {
            wrapper.and(SysTask::getState).eq(query.getState());
        }

        wrapper.orderBy(SysTask::getCreateTime, false);

        Page<SysTask> taskPage = taskMapper.paginate(page, wrapper);

        Page<TaskVO> voPage = new Page<>();
        voPage.setPageNumber(taskPage.getPageNumber());
        voPage.setPageSize(taskPage.getPageSize());
        voPage.setTotalRow(taskPage.getTotalRow());
        voPage.setRecords(taskPage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public List<TaskVO> getMyTasks() {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(column("user_id").eq(userId).or(column("assignee_id").eq(userId)))
                .orderBy(SysTask::getCreateTime, false)
                .limit(50);

        List<SysTask> tasks = taskMapper.selectListByQuery(wrapper);
        return tasks.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysTask createTask(String taskName, TaskTypeEnum taskType, String bizType, String bizParams) {
        SysTask task = new SysTask();
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setTaskName(taskName);
        task.setTaskType(taskType);
        task.setState(TaskStateEnum.RUNNING);
        task.setProgress(0);
        task.setBizType(bizType);
        task.setBizParams(bizParams);
        task.setUserId(getCurrentUserId());
        task.setStartTime(LocalDateTime.now());
        
        taskMapper.insert(task);
        log.info("创建任务：id={}, name={}, type={}", task.getId(), taskName, taskType);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long taskId, int progress) {
        SysTask task = taskMapper.selectOneById(taskId);
        if (task != null && task.getState() == TaskStateEnum.RUNNING) {
            task.setProgress(Math.min(progress, 100));
            taskMapper.update(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long taskId, String resultUrl) {
        SysTask task = taskMapper.selectOneById(taskId);
        if (task != null) {
            task.setState(TaskStateEnum.COMPLETED);
            task.setProgress(100);
            task.setResult(resultUrl);
            task.setEndTime(LocalDateTime.now());
            taskMapper.update(task);
            log.info("任务完成：id={}, result={}", taskId, resultUrl);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void failTask(Long taskId, String errorMsg) {
        SysTask task = taskMapper.selectOneById(taskId);
        if (task != null) {
            task.setState(TaskStateEnum.FAILED);
            task.setErrorMsg(errorMsg);
            task.setEndTime(LocalDateTime.now());
            taskMapper.update(task);
            log.error("任务失败：id={}, error={}", taskId, errorMsg);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long taskId) {
        taskMapper.deleteById(taskId);
    }

    @Override
    public Long getPendingCount() {
        Long userId = getCurrentUserId();
        
        // 统计我创建的进行中任务 + 指派给我的待处理任务
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysTask::getState).eq(TaskStateEnum.RUNNING)
                .and(column("user_id").eq(userId).or(column("assignee_id").eq(userId)))
        ;

        return taskMapper.selectCountByQuery(wrapper);
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }

    private TaskVO toVO(SysTask task) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setTaskName(task.getTaskName());
        vo.setType(task.getTaskType() != null ? task.getTaskType().getCode() : null);
        vo.setTypeDesc(task.getTaskType() != null ? task.getTaskType().getDesc() : null);
        vo.setState(task.getState() != null ? task.getState().getCode() : null);
        vo.setStateDesc(task.getState() != null ? task.getState().getDesc() : null);
        vo.setProgress(task.getProgress());
        vo.setResult(task.getResult());
        vo.setErrorMsg(task.getErrorMsg());
        vo.setCreateDate(task.getCreateTime());
        vo.setEndTime(task.getEndTime());
        vo.setBizType(task.getBizType());
        vo.setBizId(task.getBizId());
        vo.setActionUrl(task.getActionUrl());
        return vo;
    }

    // ============ 业务调用钩子实现 ============

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createApprovalTask(String taskName, Long assigneeId, String bizType, Long bizId, String actionUrl) {
        SysTask task = new SysTask();
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setTaskName(taskName);
        task.setTaskType(TaskTypeEnum.APPROVAL);
        task.setState(TaskStateEnum.RUNNING);
        task.setProgress(0);
        task.setBizType(bizType);
        task.setBizId(bizId);
        task.setActionUrl(actionUrl);
        task.setUserId(getCurrentUserId());      // 创建者
        task.setAssigneeId(assigneeId);          // 处理人
        task.setStartTime(LocalDateTime.now());
        
        taskMapper.insert(task);
        log.info("创建审批任务：id={}, name={}, assignee={}, biz={}/{}", 
                task.getId(), taskName, assigneeId, bizType, bizId);
        return task.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeApprovalTask(String bizType, Long bizId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysTask::getBizType).eq(bizType)
                .and(SysTask::getBizId).eq(bizId)
                .and(SysTask::getTaskType).eq(TaskTypeEnum.APPROVAL)
                .and(SysTask::getState).eq(TaskStateEnum.RUNNING);
        
        SysTask task = taskMapper.selectOneByQuery(wrapper);
        if (task != null) {
            task.setState(TaskStateEnum.COMPLETED);
            task.setProgress(100);
            task.setEndTime(LocalDateTime.now());
            taskMapper.update(task);
            log.info("完成审批任务：id={}, biz={}/{}", task.getId(), bizType, bizId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExportTask(String taskName, String bizType, String bizParams) {
        SysTask task = new SysTask();
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setTaskName(taskName);
        task.setTaskType(TaskTypeEnum.EXPORT);
        task.setState(TaskStateEnum.RUNNING);
        task.setProgress(0);
        task.setBizType(bizType);
        task.setBizParams(bizParams);
        task.setUserId(getCurrentUserId());
        task.setStartTime(LocalDateTime.now());
        
        taskMapper.insert(task);
        log.info("创建导出任务：id={}, name={}, bizType={}", task.getId(), taskName, bizType);
        return task.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeExportTask(Long taskId, String resultUrl) {
        SysTask task = taskMapper.selectOneById(taskId);
        if (task != null) {
            task.setState(TaskStateEnum.COMPLETED);
            task.setProgress(100);
            task.setResult(resultUrl);
            task.setEndTime(LocalDateTime.now());
            taskMapper.update(task);
            log.info("导出任务完成：id={}, result={}", taskId, resultUrl);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void failExportTask(Long taskId, String errorMsg) {
        SysTask task = taskMapper.selectOneById(taskId);
        if (task != null) {
            task.setState(TaskStateEnum.FAILED);
            task.setErrorMsg(errorMsg);
            task.setEndTime(LocalDateTime.now());
            taskMapper.update(task);
            log.error("导出任务失败：id={}, error={}", taskId, errorMsg);
        }
    }
}
