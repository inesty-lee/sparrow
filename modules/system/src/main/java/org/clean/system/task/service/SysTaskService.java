package org.clean.system.task.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.task.entity.SysTask;
import org.clean.system.task.enums.TaskTypeEnum;
import org.clean.system.task.query.TaskPageQuery;
import org.clean.system.task.vo.TaskVO;

import java.util.List;

public interface SysTaskService {

    /**
     * 分页获取当前用户的任务列表
     */
    Page<TaskVO> pageMyTasks(Page<SysTask> page, TaskPageQuery query);

    /**
     * 获取当前用户的任务列表
     */
    List<TaskVO> getMyTasks();

    /**
     * 创建任务
     */
    SysTask createTask(String taskName, TaskTypeEnum taskType, String bizType, String bizParams);

    /**
     * 更新任务进度
     */
    void updateProgress(Long taskId, int progress);

    /**
     * 标记任务完成
     */
    void completeTask(Long taskId, String resultUrl);

    /**
     * 标记任务失败
     */
    void failTask(Long taskId, String errorMsg);

    /**
     * 删除任务
     */
    void deleteTask(Long taskId);

    /**
     * 获取待处理任务数量
     */
    Long getPendingCount();

    // ============ 业务调用钩子 ============

    /**
     * 创建审批任务（供业务模块调用）
     * @param taskName 任务名称，如"请假审批-张三"
     * @param assigneeId 指派给谁处理
     * @param bizType 业务类型，如"leave","expense"
     * @param bizId 业务ID，如请假单ID
     * @param actionUrl 点击跳转的链接，如"/leave/detail/123"
     * @return 任务ID
     */
    Long createApprovalTask(String taskName, Long assigneeId, String bizType, Long bizId, String actionUrl);

    /**
     * 完成审批任务（业务审批通过/拒绝后调用）
     * @param bizType 业务类型
     * @param bizId 业务ID
     */
    void completeApprovalTask(String bizType, Long bizId);

    /**
     * 创建导出任务
     * @param taskName 任务名称
     * @param bizType 业务类型（如 user, order 等）
     * @param bizParams 业务参数JSON
     * @return 任务ID
     */
    Long createExportTask(String taskName, String bizType, String bizParams);

    /**
     * 完成导出任务
     * @param taskId 任务ID
     * @param resultUrl 结果文件URL
     */
    void completeExportTask(Long taskId, String resultUrl);

    /**
     * 导出任务失败
     * @param taskId 任务ID
     * @param errorMsg 错误信息
     */
    void failExportTask(Long taskId, String errorMsg);
}
