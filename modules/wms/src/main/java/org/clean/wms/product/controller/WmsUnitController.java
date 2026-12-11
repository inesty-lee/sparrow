package org.clean.wms.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.product.dto.WmsUnitSaveDTO;
import org.clean.wms.product.entity.WmsUnit;
import org.clean.wms.product.query.WmsUnitQuery;
import org.clean.wms.product.service.WmsUnitService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/unit")
@RequiredArgsConstructor
@Tag(name = "单位管理")
public class WmsUnitController {

    private final WmsUnitService unitService;

    @GetMapping("page")
    @Operation(summary = "单位-分页查询")
    public R<Page<WmsUnit>> page(Page<WmsUnit> page, WmsUnitQuery query) {
        return R.ok(unitService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "单位-列表查询")
    public R<List<WmsUnit>> list(WmsUnitQuery query) {
        return R.ok(unitService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "单位-详情")
    public R<WmsUnit> detail(@PathVariable Serializable id) {
        return R.ok(unitService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:unit:add")
    @Operation(summary = "单位-新增")
    @OperateType.Log(title = "单位-新增", operateType = OperateType.INSERT, module = "wms", targetType = "unit")
    public R<?> save(@RequestBody WmsUnitSaveDTO dto) {
        unitService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:unit:edit")
    @Operation(summary = "单位-修改")
    @OperateType.Log(title = "单位-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "unit")
    public R<?> update(@RequestBody WmsUnitSaveDTO dto) {
        unitService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:unit:delete")
    @Operation(summary = "单位-删除")
    @OperateType.Log(title = "单位-删除", operateType = OperateType.DELETE, module = "wms", targetType = "unit")
    public R<?> delete(@PathVariable Serializable id) {
        unitService.delete(id);
        return R.ok("删除成功");
    }
}
