package org.clean.wms.transfer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.transfer.dto.WmsStockTransferSaveDTO;
import org.clean.wms.transfer.entity.WmsStockTransfer;
import org.clean.wms.transfer.query.WmsStockTransferQuery;
import org.clean.wms.transfer.service.WmsStockTransferService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

@RestController
@RequestMapping("wms/transfer")
@RequiredArgsConstructor
@Tag(name = "库存调拨")
public class WmsStockTransferController {

    private final WmsStockTransferService transferService;

    @GetMapping("page")
    @Operation(summary = "调拨单-分页查询")
    public R<Page<WmsStockTransfer>> page(Page<WmsStockTransfer> page, WmsStockTransferQuery query) {
        return R.ok(transferService.page(page, query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "调拨单-详情")
    public R<?> detail(@PathVariable Serializable id) {
        return R.ok(transferService.getDetailById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:transfer:add")
    @Operation(summary = "调拨单-新增")
    @OperateType.Log(title = "调拨单-新增", operateType = OperateType.INSERT, module = "wms", targetType = "transfer")
    public R<?> save(@RequestBody WmsStockTransferSaveDTO dto) {
        transferService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:transfer:edit")
    @Operation(summary = "调拨单-修改")
    @OperateType.Log(title = "调拨单-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "transfer")
    public R<?> update(@RequestBody WmsStockTransferSaveDTO dto) {
        transferService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("submit/{id}")
    @SaCheckPermission("wms:transfer:approve")
    @Operation(summary = "调拨单-提交审批")
    @OperateType.Log(title = "调拨单-提交审批", operateType = OperateType.UPDATE, module = "wms", targetType = "transfer")
    public R<?> submit(@PathVariable Serializable id) {
        transferService.submit(id);
        return R.ok("提交成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("wms:transfer:approve")
    @Operation(summary = "调拨单-审批通过")
    @OperateType.Log(title = "调拨单-审批通过", operateType = OperateType.UPDATE, module = "wms", targetType = "transfer")
    public R<?> approve(@PathVariable Serializable id) {
        transferService.approve(id);
        return R.ok("审批成功");
    }

    @PostMapping("reject/{id}")
    @SaCheckPermission("wms:transfer:approve")
    @Operation(summary = "调拨单-审批拒绝")
    @OperateType.Log(title = "调拨单-审批拒绝", operateType = OperateType.UPDATE, module = "wms", targetType = "transfer")
    public R<?> reject(@PathVariable Serializable id) {
        transferService.reject(id);
        return R.ok("已拒绝");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:transfer:delete")
    @Operation(summary = "调拨单-删除")
    @OperateType.Log(title = "调拨单-删除", operateType = OperateType.DELETE, module = "wms", targetType = "transfer")
    public R<?> delete(@PathVariable Serializable id) {
        transferService.delete(id);
        return R.ok("删除成功");
    }
}
