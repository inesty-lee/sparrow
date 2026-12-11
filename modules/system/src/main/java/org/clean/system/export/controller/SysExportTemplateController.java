package org.clean.system.export.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.export.service.SysExportTemplateService;
import org.clean.system.export.vo.ExportColumnConfig;
import org.clean.system.export.vo.ExportTemplateVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequiredArgsConstructor
@RequestMapping("export/template")
@Tag(name = "导出模板管理")
public class SysExportTemplateController {

    private final SysExportTemplateService templateService;

    @GetMapping("list")
    @Operation(summary = "获取用户的导出模板列表")
    public R<List<ExportTemplateVO>> list(@RequestParam String moduleType) {
        Long userId = getCurrentUserId();
        return R.ok(templateService.listByModule(moduleType, userId));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取模板详情")
    public R<ExportTemplateVO> detail(@PathVariable Long id) {
        return R.ok(templateService.getById(id));
    }

    @GetMapping("default")
    @Operation(summary = "获取默认模板")
    public R<ExportTemplateVO> getDefault(@RequestParam String moduleType) {
        Long userId = getCurrentUserId();
        return R.ok(templateService.getDefaultTemplate(moduleType, userId));
    }

    @PostMapping("save")
    @SaCheckPermission("system:exportTemplate:save")
    @Operation(summary = "保存模板（新增或更新）")
    @OperateType.Log(title = "保存模板（新增或更新）", operateType = OperateType.UPDATE, module = "system", targetType = "exportTemplate")
    public R<Long> save(@RequestBody ExportTemplateVO vo) {
        return R.ok(templateService.saveOrUpdate(vo));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:exportTemplate:delete")
    @Operation(summary = "删除模板")
    @OperateType.Log(title = "删除模板", operateType = OperateType.DELETE, module = "system", targetType = "exportTemplate")
    public R<Void> delete(@PathVariable Long id) {
        templateService.delete(id);
        return R.ok();
    }

    @PutMapping("setDefault/{id}")
    @SaCheckPermission("system:exportTemplate:setDefault")
    @Operation(summary = "设为默认模板")
    @OperateType.Log(title = "设为默认模板", operateType = OperateType.UPDATE, module = "system", targetType = "exportTemplate")
    public R<Void> setDefault(@PathVariable Long id, @RequestParam String moduleType) {
        Long userId = getCurrentUserId();
        templateService.setDefault(id, moduleType, userId);
        return R.ok();
    }

    @GetMapping("availableColumns")
    @Operation(summary = "获取模块可用的导出字段")
    public R<List<ExportColumnConfig>> getAvailableColumns(@RequestParam String moduleType) {
        return R.ok(templateService.getAvailableColumns(moduleType));
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }
}
