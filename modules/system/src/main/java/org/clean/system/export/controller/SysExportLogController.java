package org.clean.system.export.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.export.service.SysExportLogService;
import org.clean.system.export.vo.ExportLogVO;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequiredArgsConstructor
@RequestMapping("export/log")
@Tag(name = "导出日志管理")
public class SysExportLogController {

    private final SysExportLogService exportLogService;

    @GetMapping("page")
    @Operation(summary = "分页查询导出日志")
    public R<Page<ExportLogVO>> page(
            @RequestParam(defaultValue = "1") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String exportType,
            @RequestParam(required = false) Long exporterId) {
        return R.ok(exportLogService.page(pageNumber, pageSize, exportType, exporterId));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取导出日志详情")
    public R<ExportLogVO> detail(@PathVariable Long id) {
        return R.ok(exportLogService.getById(id));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:exportLog:delete")
    @Operation(summary = "删除导出日志")
    @OperateType.Log(title = "删除导出日志", operateType = OperateType.DELETE, module = "system", targetType = "exportLog")
    public R<Void> delete(@PathVariable Long id) {
        exportLogService.delete(id);
        return R.ok();
    }
}
