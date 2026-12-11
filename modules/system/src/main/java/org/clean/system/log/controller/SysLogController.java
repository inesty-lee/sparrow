package org.clean.system.log.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.log.dto.SysLogQueryDTO;
import org.clean.system.log.service.SysOperLogService;
import org.clean.system.log.vo.SysLogVO;
import org.springframework.web.bind.annotation.*;

/**
 * 日志管理Controller
 */
@RestController
@RequestMapping("log")
@RequiredArgsConstructor
@Tag(name = "日志管理", description = "系统操作日志管理接口")
public class SysLogController {

    private final SysOperLogService sysOperLogService;

    @GetMapping("/page")
    @Operation(summary = "分页查询日志列表")
    public R<Page<SysLogVO>> page(SysLogQueryDTO queryDTO) {
        Page<SysLogVO> page = sysOperLogService.pageLog(queryDTO);
        return R.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询日志详情")
    public R<SysLogVO> getById(
            @Parameter(description = "日志ID", required = true)
            @PathVariable Long id) {
        SysLogVO logVO = sysOperLogService.getLogById(id);
        return R.ok(logVO);
    }

    @DeleteMapping("/batch")
    @SaCheckPermission("system:log:delete")
    @Operation(summary = "批量删除日志")
    @OperateType.Log(title = "批量删除日志", operateType = OperateType.DELETE, module = "system", targetType = "log")
    public R<Boolean> deleteBatch(
            @Parameter(description = "日志ID数组", required = true)
            @RequestBody Long[] ids) {
        boolean success = sysOperLogService.deleteLogs(ids);
        return success ? R.ok(true) : R.fail("删除失败");
    }

    @DeleteMapping("/clear")
    @SaCheckPermission("system:log:clear")
    @Operation(summary = "清空日志")
    @OperateType.Log(title = "清空日志", operateType = OperateType.DELETE, module = "system", targetType = "log")
    public R<Boolean> clear(
            @Parameter(description = "保留最近N天的日志，默认30天")
            @RequestParam(required = false, defaultValue = "30") Integer days,
            @Parameter(description = "日志类型：0-操作日志，1-登录日志")
            @RequestParam(required = false) String logType) {
        boolean success;
        if (logType != null) {
            success = sysOperLogService.clearLogsByType(logType, days);
        } else {
            success = sysOperLogService.clearLogs(days);
        }
        return success ? R.ok(true) : R.fail("清空失败");
    }
}
