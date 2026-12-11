package org.clean.system.task.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.task.entity.SysTask;
import org.clean.system.task.query.TaskPageQuery;
import org.clean.system.task.service.SysTaskService;
import org.clean.system.task.vo.TaskVO;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@Tag(name = "任务中心")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class SysTaskController {

    private final SysTaskService taskService;

    @Operation(summary = "分页获取我的任务列表")
    @GetMapping("/page")
    public R<Page<TaskVO>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                 TaskPageQuery query) {
        Page<SysTask> page = new Page<>(pageNumber, pageSize);
        return R.ok(taskService.pageMyTasks(page, query));
    }

    @Operation(summary = "获取待处理任务数量")
    @GetMapping("/pendingCount")
    public R<Long> pendingCount() {
        return R.ok(taskService.getPendingCount());
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/delete/{id}")
    @OperateType.Log(title = "删除任务", operateType = OperateType.DELETE, module = "system", targetType = "task")
    public R<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return R.ok();
    }
}
