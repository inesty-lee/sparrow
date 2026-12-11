package org.clean.system.todo.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.task.entity.SysTask;
import org.clean.system.task.enums.TaskStateEnum;
import org.clean.system.task.enums.TaskTypeEnum;
import org.clean.system.task.mapper.SysTaskMapper;
import org.clean.system.todo.service.TodoCenterService;
import org.clean.system.todo.vo.DoneVO;
import org.clean.system.todo.vo.TodoVO;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.entity.WfTask;
import org.clean.system.workflow.entity.WfTaskAssignee;
import org.clean.system.workflow.enums.AssigneeStatus;
import org.clean.system.workflow.mapper.WfInstanceMapper;
import org.clean.system.workflow.mapper.WfTaskAssigneeMapper;
import org.clean.system.workflow.mapper.WfTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TodoCenterServiceImpl implements TodoCenterService {

    private final WfTaskAssigneeMapper assigneeMapper;
    private final WfTaskMapper taskMapper;
    private final WfInstanceMapper instanceMapper;
    private final SysTaskMapper sysTaskMapper;

    @Override
    public List<TodoVO> getMyTodoList() {
        Long userId = getCurrentUserId();
        List<TodoVO> result = new ArrayList<>();

        List<TodoVO> approvalTodos = getApprovalTodos(userId);
        result.addAll(approvalTodos);

        List<TodoVO> taskTodos = getAsyncTaskTodos(userId);
        result.addAll(taskTodos);

        result.sort(Comparator.comparing(TodoVO::getCreateTime).reversed());

        return result.stream().limit(10).collect(Collectors.toList());
    }

    @Override
    public long getMyTodoCount() {
        Long userId = getCurrentUserId();
        long count = 0;

        QueryWrapper approvalWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING);
        count += assigneeMapper.selectCountByQuery(approvalWrapper);

        QueryWrapper taskWrapper = QueryWrapper.create()
                .where(SysTask::getUserId).eq(userId)
                .and(SysTask::getState).eq(TaskStateEnum.RUNNING);
        count += sysTaskMapper.selectCountByQuery(taskWrapper);

        return count;
    }

    @Override
    public Page<TodoVO> getMyTodoPage(Page<TodoVO> page, String todoType) {
        Long userId = getCurrentUserId();
        List<TodoVO> allTodos = new ArrayList<>();

        if (!StringUtils.hasText(todoType) || "approval".equals(todoType)) {
            allTodos.addAll(getApprovalTodos(userId));
        }

        if (!StringUtils.hasText(todoType) || "task".equals(todoType)) {
            allTodos.addAll(getAsyncTaskTodos(userId));
        }

        allTodos.sort(Comparator.comparing(TodoVO::getCreateTime).reversed());

        int total = allTodos.size();
        int pageNumber = (int) page.getPageNumber();
        int pageSize = (int) page.getPageSize();
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<TodoVO> pageData = fromIndex < total ? allTodos.subList(fromIndex, toIndex) : new ArrayList<>();

        Page<TodoVO> result = new Page<>();
        result.setPageNumber(pageNumber);
        result.setPageSize(pageSize);
        result.setTotalRow(total);
        result.setRecords(pageData);
        return result;
    }

    @Override
    public Page<DoneVO> getMyDonePage(Page<DoneVO> page, String todoType) {
        Long userId = getCurrentUserId();
        List<DoneVO> allDones = new ArrayList<>();

        if (!StringUtils.hasText(todoType) || "approval".equals(todoType)) {
            allDones.addAll(getApprovalDones(userId));
        }

        if (!StringUtils.hasText(todoType) || "task".equals(todoType)) {
            allDones.addAll(getAsyncTaskDones(userId));
        }

        allDones.sort(Comparator.comparing(DoneVO::getFinishTime).reversed());

        int total = allDones.size();
        int pageNumber = (int) page.getPageNumber();
        int pageSize = (int) page.getPageSize();
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<DoneVO> pageData = fromIndex < total ? allDones.subList(fromIndex, toIndex) : new ArrayList<>();

        Page<DoneVO> result = new Page<>();
        result.setPageNumber(pageNumber);
        result.setPageSize(pageSize);
        result.setTotalRow(total);
        result.setRecords(pageData);
        return result;
    }

    private List<TodoVO> getApprovalTodos(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING)
                .orderBy(WfTaskAssignee::getCreateTime, false);

        List<WfTaskAssignee> assignees = assigneeMapper.selectListByQuery(wrapper);
        if (assignees.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> taskIds = assignees.stream().map(WfTaskAssignee::getTaskId).distinct().collect(Collectors.toList());
        List<WfTask> tasks = taskMapper.selectListByIds(taskIds);
        List<Long> instanceIds = tasks.stream().map(WfTask::getInstanceId).distinct().collect(Collectors.toList());
        List<WfInstance> instances = instanceMapper.selectListByIds(instanceIds);

        java.util.Map<Long, WfTask> taskMap = tasks.stream().collect(Collectors.toMap(WfTask::getId, t -> t));
        java.util.Map<Long, WfInstance> instanceMap = instances.stream().collect(Collectors.toMap(WfInstance::getId, i -> i));

        List<TodoVO> result = new ArrayList<>();
        for (WfTaskAssignee assignee : assignees) {
            WfTask task = taskMap.get(assignee.getTaskId());
            if (task == null) continue;
            WfInstance instance = instanceMap.get(task.getInstanceId());
            if (instance == null) continue;

            TodoVO vo = new TodoVO();
            vo.setId("approval_" + assignee.getId());
            vo.setTodoType("approval");
            vo.setTodoTypeDesc("审批待办");
            vo.setTitle(instance.getTitle());
            vo.setSummary(instance.getTemplateName() + " - " + task.getNodeName());
            vo.setStatus(0);
            vo.setStatusDesc("待审批");
            vo.setPriority(2);
            vo.setInitiatorName(instance.getApplicantName());
            vo.setCreateTime(assignee.getCreateTime());
            vo.setActionUrl("/workflow/approval?instanceId=" + instance.getId());
            vo.setBizType(instance.getBizType());
            vo.setBizId(instance.getBizId());
            result.add(vo);
        }
        return result;
    }

    private List<TodoVO> getAsyncTaskTodos(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysTask::getUserId).eq(userId)
                .and(SysTask::getState).eq(TaskStateEnum.RUNNING)
                .orderBy(SysTask::getCreateTime, false);

        List<SysTask> tasks = sysTaskMapper.selectListByQuery(wrapper);

        List<TodoVO> result = new ArrayList<>();
        for (SysTask task : tasks) {
            TodoVO vo = new TodoVO();
            vo.setId("task_" + task.getId());
            vo.setTodoType("task");
            vo.setTodoTypeDesc("异步任务");
            vo.setTitle(task.getTaskName());
            vo.setSummary(getTaskTypeDesc(task.getTaskType()) + " - 进度: " + task.getProgress() + "%");
            vo.setStatus(task.getState() != null ? task.getState().getCode() : 0);
            vo.setStatusDesc(task.getState() != null ? task.getState().getDesc() : "执行中");
            vo.setPriority(1);
            vo.setCreateTime(task.getCreateTime());
            vo.setProgress(task.getProgress());
            vo.setResultUrl(task.getResult());
            result.add(vo);
        }
        return result;
    }

    private List<DoneVO> getApprovalDones(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).in(AssigneeStatus.APPROVED, AssigneeStatus.REJECTED, AssigneeStatus.TRANSFERRED)
                .orderBy(WfTaskAssignee::getFinishTime, false);

        List<WfTaskAssignee> assignees = assigneeMapper.selectListByQuery(wrapper);
        if (assignees.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> taskIds = assignees.stream().map(WfTaskAssignee::getTaskId).distinct().collect(Collectors.toList());
        List<WfTask> tasks = taskMapper.selectListByIds(taskIds);
        List<Long> instanceIds = tasks.stream().map(WfTask::getInstanceId).distinct().collect(Collectors.toList());
        List<WfInstance> instances = instanceMapper.selectListByIds(instanceIds);

        java.util.Map<Long, WfTask> taskMap = tasks.stream().collect(Collectors.toMap(WfTask::getId, t -> t));
        java.util.Map<Long, WfInstance> instanceMap = instances.stream().collect(Collectors.toMap(WfInstance::getId, i -> i));

        List<DoneVO> result = new ArrayList<>();
        for (WfTaskAssignee assignee : assignees) {
            WfTask task = taskMap.get(assignee.getTaskId());
            if (task == null) continue;
            WfInstance instance = instanceMap.get(task.getInstanceId());
            if (instance == null) continue;

            DoneVO vo = new DoneVO();
            vo.setId("approval_" + assignee.getId());
            vo.setTodoType("approval");
            vo.setTodoTypeDesc("审批");
            vo.setTitle(instance.getTitle());
            vo.setSummary(instance.getTemplateName() + " - " + task.getNodeName());
            vo.setStatus(assignee.getStatus() != null ? assignee.getStatus().getCode() : 0);
            vo.setStatusDesc(getAssigneeStatusDesc(assignee.getStatus()));
            vo.setResult(getAssigneeStatusDesc(assignee.getStatus()));
            vo.setComment(assignee.getComment());
            vo.setInitiatorName(instance.getApplicantName());
            vo.setCreateTime(assignee.getCreateTime());
            vo.setFinishTime(assignee.getFinishTime());
            vo.setActionUrl("/workflow/approval?instanceId=" + instance.getId());
            vo.setBizType(instance.getBizType());
            vo.setBizId(instance.getBizId());
            result.add(vo);
        }
        return result;
    }

    private List<DoneVO> getAsyncTaskDones(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysTask::getUserId).eq(userId)
                .and(SysTask::getState).in(TaskStateEnum.COMPLETED, TaskStateEnum.FAILED)
                .orderBy(SysTask::getEndTime, false);

        List<SysTask> tasks = sysTaskMapper.selectListByQuery(wrapper);

        List<DoneVO> result = new ArrayList<>();
        for (SysTask task : tasks) {
            DoneVO vo = new DoneVO();
            vo.setId("task_" + task.getId());
            vo.setTodoType("task");
            vo.setTodoTypeDesc("异步任务");
            vo.setTitle(task.getTaskName());
            vo.setSummary(getTaskTypeDesc(task.getTaskType()));
            vo.setStatus(task.getState() != null ? task.getState().getCode() : 0);
            vo.setStatusDesc(task.getState() != null ? task.getState().getDesc() : "完成");
            vo.setResult(task.getState() == TaskStateEnum.COMPLETED ? "执行成功" : "执行失败");
            vo.setComment(task.getErrorMsg());
            vo.setCreateTime(task.getCreateTime());
            vo.setFinishTime(task.getEndTime());
            result.add(vo);
        }
        return result;
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }

    private String getTaskTypeDesc(TaskTypeEnum type) {
        if (type == null) return "未知";
        return type.getDesc();
    }

    private String getAssigneeStatusDesc(AssigneeStatus status) {
        if (status == null) return "未知";
        return status.getDesc();
    }
}
