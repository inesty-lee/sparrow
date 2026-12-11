package org.clean.mes.workorder.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.workorder.dto.MesWorkOrderRecordDTO;
import org.clean.mes.workorder.dto.MesWorkOrderSaveDTO;
import org.clean.mes.workorder.entity.MesWorkOrder;
import org.clean.mes.workorder.entity.MesWorkOrderRecord;
import org.clean.mes.workorder.query.MesWorkOrderQuery;
import org.clean.mes.workorder.service.MesWorkOrderService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mes/workOrder")
@RequiredArgsConstructor
@Tag(name = "MES工单管理")
public class MesWorkOrderController {

    private final MesWorkOrderService workOrderService;

    @GetMapping("page")
    @Operation(summary = "工单-分页查询")
    public R<Page<MesWorkOrder>> page(Page<MesWorkOrder> page, MesWorkOrderQuery query) {
        return R.ok(workOrderService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "工单-列表查询")
    public R<List<MesWorkOrder>> list(MesWorkOrderQuery query) {
        return R.ok(workOrderService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "工单-详情")
    public R<MesWorkOrder> detail(@PathVariable Serializable id) {
        return R.ok(workOrderService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("mes:workorder:add")
    @Operation(summary = "工单-新增")
    @OperateType.Log(title = "工单-新增", operateType = OperateType.INSERT, module = "mes", targetType = "workOrder")
    public R<?> save(@RequestBody MesWorkOrderSaveDTO dto) {
        workOrderService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("mes:workorder:update")
    @Operation(summary = "工单-修改")
    @OperateType.Log(title = "工单-修改", operateType = OperateType.UPDATE, module = "mes", targetType = "workOrder")
    public R<?> update(@RequestBody MesWorkOrderSaveDTO dto) {
        workOrderService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:workorder:delete")
    @Operation(summary = "工单-删除")
    @OperateType.Log(title = "工单-删除", operateType = OperateType.DELETE, module = "mes", targetType = "workOrder")
    public R<?> delete(@PathVariable Serializable id) {
        workOrderService.delete(id);
        return R.ok("删除成功");
    }

    @PostMapping("start/{id}")
    @SaCheckPermission("mes:workorder:start")
    @Operation(summary = "工单-开始")
    @OperateType.Log(title = "工单-开始", operateType = OperateType.UPDATE, module = "mes", targetType = "workOrder")
    public R<?> start(@PathVariable Long id) {
        workOrderService.start(id);
        return R.ok("工单已启动");
    }

    @PostMapping("pause/{id}")
    @SaCheckPermission("mes:workorder:pause")
    @Operation(summary = "工单-暂停")
    @OperateType.Log(title = "工单-暂停", operateType = OperateType.UPDATE, module = "mes", targetType = "workOrder")
    public R<?> pause(@PathVariable Long id) {
        workOrderService.pause(id);
        return R.ok("工单已暂停");
    }

    @PostMapping("complete/{id}")
    @SaCheckPermission("mes:workorder:complete")
    @Operation(summary = "工单-完成")
    @OperateType.Log(title = "工单-完成", operateType = OperateType.UPDATE, module = "mes", targetType = "workOrder")
    public R<?> complete(@PathVariable Long id) {
        workOrderService.complete(id);
        return R.ok("工单已完成");
    }

    @PostMapping("cancel/{id}")
    @SaCheckPermission("mes:workorder:cancel")
    @Operation(summary = "工单-取消")
    @OperateType.Log(title = "工单-取消", operateType = OperateType.UPDATE, module = "mes", targetType = "workOrder")
    public R<?> cancel(@PathVariable Long id) {
        workOrderService.cancel(id);
        return R.ok("工单已取消");
    }

    @GetMapping("records/{workOrderId}")
    @Operation(summary = "工单-记录查询")
    public R<List<MesWorkOrderRecord>> records(@PathVariable Long workOrderId) {
        return R.ok(workOrderService.getRecords(workOrderId));
    }

    @PostMapping("record")
    @SaCheckPermission("mes:workorder:record")
    @Operation(summary = "工单-添加记录")
    @OperateType.Log(title = "工单-添加记录", operateType = OperateType.INSERT, module = "mes", targetType = "workOrder")
    public R<?> record(@RequestBody MesWorkOrderRecordDTO dto) {
        workOrderService.addRecord(dto);
        return R.ok("记录添加成功");
    }

    @GetMapping("statistics")
    @Operation(summary = "工单-统计")
    public R<Map<String, Object>> statistics() {
        return R.ok(workOrderService.getStatistics());
    }
}
