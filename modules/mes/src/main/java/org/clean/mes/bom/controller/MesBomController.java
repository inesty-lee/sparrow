package org.clean.mes.bom.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.bom.dto.MesBomSaveDTO;
import org.clean.mes.bom.entity.MesBom;
import org.clean.mes.bom.entity.MesBomMaterial;
import org.clean.mes.bom.query.MesBomQuery;
import org.clean.mes.bom.service.MesBomService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("/mes/bom")
@RequiredArgsConstructor
@Tag(name = "MES物料清单管理")
public class MesBomController {

    private final MesBomService bomService;

    @GetMapping("page")
    @Operation(summary = "BOM-分页查询")
    public R<Page<MesBom>> page(Page<MesBom> page, MesBomQuery query) {
        return R.ok(bomService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "BOM-列表查询")
    public R<List<MesBom>> list(MesBomQuery query) {
        return R.ok(bomService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "BOM-详情")
    public R<MesBom> detail(@PathVariable Serializable id) {
        return R.ok(bomService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("mes:bom:add")
    @Operation(summary = "BOM-新增")
    @OperateType.Log(title = "BOM-新增", operateType = OperateType.INSERT, module = "mes", targetType = "bom")
    public R<?> save(@RequestBody MesBomSaveDTO dto) {
        bomService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("mes:bom:update")
    @Operation(summary = "BOM-修改")
    @OperateType.Log(title = "BOM-修改", operateType = OperateType.UPDATE, module = "mes", targetType = "bom")
    public R<?> update(@RequestBody MesBomSaveDTO dto) {
        bomService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:bom:delete")
    @Operation(summary = "BOM-删除")
    @OperateType.Log(title = "BOM-删除", operateType = OperateType.DELETE, module = "mes", targetType = "bom")
    public R<?> delete(@PathVariable Serializable id) {
        bomService.delete(id);
        return R.ok("删除成功");
    }

    @GetMapping("materials/{bomId}")
    @Operation(summary = "BOM-获取物料列表")
    public R<List<MesBomMaterial>> materials(@PathVariable Serializable bomId) {
        return R.ok(bomService.getMaterials(bomId));
    }
}
