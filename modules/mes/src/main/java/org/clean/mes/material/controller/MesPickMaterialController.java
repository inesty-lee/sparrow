package org.clean.mes.material.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.material.dto.MesPickMaterialSaveDTO;
import org.clean.mes.material.entity.MesPickMaterial;
import org.clean.mes.material.entity.MesPickMaterialDetail;
import org.clean.mes.material.service.MesPickMaterialService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("/mes/pickMaterial")
@RequiredArgsConstructor
@Tag(name = "MES领料管理")
public class MesPickMaterialController {

    private final MesPickMaterialService pickMaterialService;

    @GetMapping("page")
    @Operation(summary = "领料-分页查询")
    public R<Page<MesPickMaterial>> page(Page<MesPickMaterial> page) {
        return R.ok(pickMaterialService.page(page));
    }

    @GetMapping("list")
    @Operation(summary = "领料-列表查询")
    public R<List<MesPickMaterial>> list() {
        return R.ok(pickMaterialService.list());
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "领料-详情")
    public R<MesPickMaterial> detail(@PathVariable Serializable id) {
        return R.ok(pickMaterialService.getById(id));
    }

    @PostMapping("createByWorkOrder/{workOrderId}")
    @SaCheckPermission("mes:pickMaterial:save")
    @Operation(summary = "根据工单生成领料单")
    @OperateType.Log(title = "根据工单生成领料单", operateType = OperateType.INSERT, module = "mes", targetType = "pickMaterial")
    public R<MesPickMaterial> createByWorkOrder(@PathVariable Long workOrderId) {
        MesPickMaterial pick = pickMaterialService.createByWorkOrder(workOrderId);
        return R.ok(pick);
    }

    @PostMapping("save")
    @SaCheckPermission("mes:pickMaterial:save")
    @Operation(summary = "领料-新增")
    @OperateType.Log(title = "领料-新增", operateType = OperateType.INSERT, module = "mes", targetType = "pickMaterial")
    public R<?> save(@RequestBody MesPickMaterialSaveDTO dto) {
        pickMaterialService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:pickMaterial:delete")
    @Operation(summary = "领料-删除")
    @OperateType.Log(title = "领料-删除", operateType = OperateType.DELETE, module = "mes", targetType = "pickMaterial")
    public R<?> delete(@PathVariable Serializable id) {
        pickMaterialService.delete(id);
        return R.ok("删除成功");
    }

    @PostMapping("confirm/{id}")
    @SaCheckPermission("mes:pickMaterial:confirm")
    @Operation(summary = "领料-确认")
    @OperateType.Log(title = "领料-确认", operateType = OperateType.UPDATE, module = "mes", targetType = "pickMaterial")
    public R<?> confirmPick(@PathVariable Long id) {
        pickMaterialService.confirmPick(id);
        return R.ok("确认成功");
    }

    @PostMapping("cancel/{id}")
    @SaCheckPermission("mes:pickMaterial:cancel")
    @Operation(summary = "领料-取消")
    @OperateType.Log(title = "领料-取消", operateType = OperateType.UPDATE, module = "mes", targetType = "pickMaterial")
    public R<?> cancel(@PathVariable Long id) {
        pickMaterialService.cancel(id);
        return R.ok("取消成功");
    }

    @GetMapping("details/{pickId}")
    @Operation(summary = "领料-明细列表")
    public R<List<MesPickMaterialDetail>> details(@PathVariable Long pickId) {
        return R.ok(pickMaterialService.getDetails(pickId));
    }
}
