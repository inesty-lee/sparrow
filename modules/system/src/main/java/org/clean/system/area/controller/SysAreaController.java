package org.clean.system.area.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.area.dto.AreaModifyDTO;
import org.clean.system.area.dto.AreaSaveDTO;
import org.clean.system.area.entity.SysArea;
import org.clean.system.area.entity.SysAreaVersion;
import org.clean.system.area.query.AreaPageQuery;
import org.clean.system.area.service.SysAreaService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("area")
@RequiredArgsConstructor
@Tag(name = "区域管理")
public class SysAreaController {

    private final SysAreaService areaService;

    @GetMapping("page")
    @Operation(summary = "区域-分页")
    public R<Page<SysArea>> page(Page<SysArea> areaPage, AreaPageQuery areaPageQuery) {
        Page<SysArea> page = areaService.pageArea(areaPage, areaPageQuery);
        return R.ok(page);
    }

    @GetMapping("list")
    @Operation(summary = "区域-列表")
    public R<List<SysArea>> list(AreaPageQuery areaPageQuery) {
        List<SysArea> list = areaService.listArea(areaPageQuery);
        return R.ok(list);
    }

    @GetMapping("tree")
    @Operation(summary = "区域-树形结构（完整）")
    public R<List<SysArea>> tree() {
        List<SysArea> result = areaService.tree();
        return R.ok(result);
    }

    @GetMapping("tree-page")
    @Operation(summary = "区域-树形结构（顶层分页）")
    public R<Page<SysArea>> treePage(Page<SysArea> page) {
        Page<SysArea> result = areaService.treePage(page);
        return R.ok(result);
    }

    @GetMapping("versions")
    @Operation(summary = "区域-数据版本列表")
    public R<List<SysAreaVersion>> versions() {
        return R.ok(areaService.listVersions());
    }

    @PostMapping("save")
    @Operation(summary = "添加区域")
    @SaCheckPermission("system:area:add")
    @OperateType.Log(title = "添加区域", operateType = OperateType.INSERT, module = "system", targetType = "area")
    public R<?> saveArea(@RequestBody AreaSaveDTO areaSaveDTO) {
        areaService.saveArea(areaSaveDTO);
        return R.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新区域")
    @SaCheckPermission("system:area:update")
    @OperateType.Log(title = "更新区域", operateType = OperateType.UPDATE, module = "system", targetType = "area")
    public R<?> update(@RequestBody AreaModifyDTO areaModifyDTO) {
        areaService.updateArea(areaModifyDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除区域")
    @SaCheckPermission("system:area:delete")
    @OperateType.Log(title = "删除区域", operateType = OperateType.DELETE, module = "system", targetType = "area")
    public R<?> delete(@RequestParam Serializable serializableId) {
        areaService.deleteArea(serializableId);
        return R.ok();
    }

}
