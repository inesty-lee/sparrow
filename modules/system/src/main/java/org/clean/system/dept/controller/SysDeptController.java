package org.clean.system.dept.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.dept.dto.DeptModifyDTO;
import org.clean.system.dept.dto.DeptSaveDTO;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.query.DeptPageQuery;
import org.clean.system.dept.service.SysDeptService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("dept")
@RequiredArgsConstructor
@Tag(name = "部门管理")
public class SysDeptController {

    private final SysDeptService deptService;

    @GetMapping("page")
    @Operation(summary = "部门-分页")
    public R<Page<SysDept>> page(Page<SysDept> deptPage, DeptPageQuery deptPageQuery) {
        Page<SysDept> page = deptService.pageDept(deptPage, deptPageQuery);
        return R.ok(page);
    }

    @GetMapping("list")
    @Operation(summary = "部门-列表")
    public R<List<SysDept>> list(DeptPageQuery deptPageQuery) {
        List<SysDept> list = deptService.listDept(deptPageQuery);
        return R.ok(list);
    }

    @GetMapping("tree")
    @Operation(summary = "部门-树形结构（完整）")
    public R<List<SysDept>> tree() {
        List<SysDept> result = deptService.tree();
        return R.ok(result);
    }

    @GetMapping("tree-page")
    @Operation(summary = "部门-树形结构（顶层分页）")
    public R<Page<SysDept>> treePage(Page<SysDept> page) {
        Page<SysDept> result = deptService.treePage(page);
        return R.ok(result);
    }

    @PostMapping("save")
    @Operation(summary = "添加部门")
    @SaCheckPermission("system:dept:add")
    @OperateType.Log(title = "添加部门", operateType = OperateType.INSERT, module = "system", targetType = "dept")
    public R<?> saveDept(@RequestBody DeptSaveDTO deptSaveDTO) {
        deptService.saveDept(deptSaveDTO);
        return R.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新部门")
    @SaCheckPermission("system:dept:update")
    @OperateType.Log(title = "更新部门", operateType = OperateType.UPDATE, module = "system", targetType = "dept")
    public R<?> update(@RequestBody DeptModifyDTO deptModifyDTO) {
        deptService.updateDept(deptModifyDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除部门")
    @SaCheckPermission("system:dept:delete")
    @OperateType.Log(title = "删除部门", operateType = OperateType.DELETE, module = "system", targetType = "dept")
    public R<?> delete(@RequestParam Serializable serializableId) {
        deptService.deleteDept(serializableId);
        return R.ok();
    }

}
