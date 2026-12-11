package org.clean.mes.material.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.material.dto.MesMaterialSaveDTO;
import org.clean.mes.material.entity.MesMaterial;
import org.clean.mes.material.query.MesMaterialQuery;
import org.clean.mes.material.service.MesMaterialService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("/mes/material")
@RequiredArgsConstructor
@Tag(name = "MES物料管理")
public class MesMaterialController {

    private final MesMaterialService materialService;

    @GetMapping("page")
    @Operation(summary = "物料-分页查询")
    public R<Page<MesMaterial>> page(Page<MesMaterial> page, MesMaterialQuery query) {
        return R.ok(materialService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "物料-列表查询")
    public R<List<MesMaterial>> list(MesMaterialQuery query) {
        return R.ok(materialService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "物料-详情")
    public R<MesMaterial> detail(@PathVariable Serializable id) {
        return R.ok(materialService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("mes:material:add")
    @Operation(summary = "物料-新增")
    @OperateType.Log(title = "物料-新增", operateType = OperateType.INSERT, module = "mes", targetType = "material")
    public R<?> save(@RequestBody MesMaterialSaveDTO dto) {
        materialService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("mes:material:update")
    @Operation(summary = "物料-修改")
    @OperateType.Log(title = "物料-修改", operateType = OperateType.UPDATE, module = "mes", targetType = "material")
    public R<?> update(@RequestBody MesMaterialSaveDTO dto) {
        materialService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:material:delete")
    @Operation(summary = "物料-删除")
    @OperateType.Log(title = "物料-删除", operateType = OperateType.DELETE, module = "mes", targetType = "material")
    public R<?> delete(@PathVariable Serializable id) {
        materialService.delete(id);
        return R.ok("删除成功");
    }
}
