package org.clean.system.job.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.job.entity.SysJob;
import org.clean.system.job.entity.SysJobLog;
import org.clean.system.job.service.SysJobService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.clean.common.log.OperateType;

/**
 * 定时任务管理
 */
@Tag(name = "定时任务管理")
@RestController
@RequestMapping("/system/job")
@RequiredArgsConstructor
public class SysJobController {

    private final SysJobService jobService;

    @Operation(summary = "分页查询任务")
    @GetMapping("/page")
    public R<Page<SysJob>> page(Page<SysJob> page, @RequestParam(required = false) String jobName) {
        return R.ok(jobService.page(page, jobName));
    }

    @Operation(summary = "可用任务处理器列表")
    @GetMapping("/handlers")
    public R<List<Map<String, String>>> handlers() {
        return R.ok(jobService.handlers());
    }

    @Operation(summary = "新增任务")
    @PostMapping("/save")
    @SaCheckPermission("system:job:add")
    @OperateType.Log(title = "新增任务", operateType = OperateType.INSERT, module = "system", targetType = "job")
    public R<?> save(@RequestBody SysJob job) {
        jobService.save(job);
        return R.ok();
    }

    @Operation(summary = "修改任务")
    @PostMapping("/update")
    @SaCheckPermission("system:job:update")
    @OperateType.Log(title = "修改任务", operateType = OperateType.UPDATE, module = "system", targetType = "job")
    public R<?> update(@RequestBody SysJob job) {
        jobService.update(job);
        return R.ok();
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:job:delete")
    @OperateType.Log(title = "删除任务", operateType = OperateType.DELETE, module = "system", targetType = "job")
    public R<?> delete(@PathVariable Long id) {
        jobService.delete(id);
        return R.ok();
    }

    @Operation(summary = "启用/停止任务")
    @PostMapping("/state/{id}")
    @SaCheckPermission("system:job:update")
    @OperateType.Log(title = "启用/停止任务", operateType = OperateType.UPDATE, module = "system", targetType = "job")
    public R<?> changeState(@PathVariable Long id, @RequestParam Integer status) {
        jobService.changeStatus(id, status);
        return R.ok();
    }

    @Operation(summary = "手动执行一次")
    @PostMapping("/run/{id}")
    @SaCheckPermission("system:job:run")
    @OperateType.Log(title = "手动执行一次", operateType = OperateType.UPDATE, module = "system", targetType = "job")
    public R<?> runOnce(@PathVariable Long id) {
        jobService.runOnce(id);
        return R.ok("已触发执行");
    }

    @Operation(summary = "任务执行日志分页")
    @GetMapping("/logs")
    public R<Page<SysJobLog>> logs(Page<SysJobLog> page, @RequestParam(required = false) Long jobId) {
        return R.ok(jobService.logs(page, jobId));
    }
}
