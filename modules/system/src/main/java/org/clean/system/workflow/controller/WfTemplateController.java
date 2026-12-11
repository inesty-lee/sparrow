package org.clean.system.workflow.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.workflow.dto.TemplateDTO;
import org.clean.system.workflow.service.WfTemplateService;
import org.clean.system.workflow.vo.TemplateVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 流程模板管理
 */
@Tag(name = "流程模板管理")
@RestController
@RequestMapping("/wf/template")
@RequiredArgsConstructor
public class WfTemplateController {

    private final WfTemplateService templateService;

    @Operation(summary = "获取模板列表")
    @GetMapping("/list")
    public R<List<TemplateVO>> list(@RequestParam(required = false) Integer templateType) {
        return R.ok(templateService.list(templateType));
    }

    @Operation(summary = "分页查询模板")
    @GetMapping("/page")
    public R<Page<TemplateVO>> page(Page<TemplateVO> page, @RequestParam(required = false) String name) {
        return R.ok(templateService.page(page, name));
    }

    @Operation(summary = "获取模板详情")
    @GetMapping("/{id}")
    public R<TemplateVO> getById(@PathVariable Long id) {
        return R.ok(templateService.getById(id));
    }

    @Operation(summary = "保存模板")
    @PostMapping("/save")
    @SaCheckPermission("system:wf:template:add")
    @OperateType.Log(title = "保存模板", operateType = OperateType.INSERT, module = "system", targetType = "wfTemplate")
    public R<Void> save(@Valid @RequestBody TemplateDTO dto) {
        templateService.save(dto);
        return R.ok();
    }

    @Operation(summary = "删除模板")
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:wf:template:delete")
    @OperateType.Log(title = "删除模板", operateType = OperateType.DELETE, module = "system", targetType = "wfTemplate")
    public R<Void> delete(@PathVariable Long id) {
        templateService.delete(id);
        return R.ok();
    }

    @Operation(summary = "启用/禁用模板")
    @PostMapping("/state/{id}")
    @SaCheckPermission("system:wf:template:update")
    @OperateType.Log(title = "启用/禁用模板", operateType = OperateType.UPDATE, module = "system", targetType = "wfTemplate")
    public R<Void> updateState(@PathVariable Long id, @RequestParam Integer state) {
        templateService.updateState(id, state);
        return R.ok();
    }

    @Operation(summary = "解析流程节点审批人")
    @PostMapping("/resolveApprovers/{templateId}")
    @OperateType.Log(title = "解析流程节点审批人", operateType = OperateType.INSERT, module = "system", targetType = "wfTemplate")
    public R<Map<String, List<Map<String, Object>>>> resolveApprovers(
            @PathVariable Long templateId,
            @RequestParam(required = false) Long applicantId) {
        return R.ok(templateService.resolveApprovers(templateId, applicantId));
    }
}
