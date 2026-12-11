package org.clean.wms.purchase.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.purchase.dto.WmsPurchaseSaveDTO;
import org.clean.wms.purchase.query.WmsPurchaseQuery;
import org.clean.wms.purchase.service.WmsPurchaseService;
import org.clean.wms.purchase.vo.WmsPurchaseVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("wms/purchase")
@RequiredArgsConstructor
@Tag(name = "采购管理")
public class WmsPurchaseController {

    private final WmsPurchaseService purchaseService;

    @GetMapping("page")
    @Operation(summary = "采购单-分页查询")
    public R<Page<WmsPurchaseVO>> page(Page<WmsPurchaseVO> page, WmsPurchaseQuery query) {
        return R.ok(purchaseService.page(page, query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "采购单-详情")
    public R<WmsPurchaseVO> detail(@PathVariable Long id) {
        return R.ok(purchaseService.getDetailById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:purchase:add")
    @Operation(summary = "采购单-新增")
    @OperateType.Log(title = "采购单-新增", operateType = OperateType.INSERT, module = "wms", targetType = "purchase")
    public R<?> save(@RequestBody WmsPurchaseSaveDTO dto) {
        purchaseService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:purchase:edit")
    @Operation(summary = "采购单-修改")
    @OperateType.Log(title = "采购单-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "purchase")
    public R<?> update(@RequestBody WmsPurchaseSaveDTO dto) {
        purchaseService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:purchase:delete")
    @Operation(summary = "采购单-删除")
    @OperateType.Log(title = "采购单-删除", operateType = OperateType.DELETE, module = "wms", targetType = "purchase")
    public R<?> delete(@PathVariable Long id) {
        purchaseService.delete(id);
        return R.ok("删除成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("wms:purchase:approve")
    @Operation(summary = "采购单-审核")
    @OperateType.Log(title = "采购单-审核", operateType = OperateType.UPDATE, module = "wms", targetType = "purchase")
    public R<?> approve(@PathVariable Long id) {
        purchaseService.approve(id);
        return R.ok("审核成功");
    }

    @PostMapping("receive/{id}")
    @SaCheckPermission("wms:purchase:receive")
    @Operation(summary = "采购单-收货")
    @OperateType.Log(title = "采购单-收货", operateType = OperateType.UPDATE, module = "wms", targetType = "purchase")
    public R<?> receive(@PathVariable Long id) {
        purchaseService.receive(id);
        return R.ok("收货成功");
    }

    @PostMapping("cancel/{id}")
    @SaCheckPermission("wms:purchase:approve")
    @Operation(summary = "采购单-取消")
    @OperateType.Log(title = "采购单-取消", operateType = OperateType.UPDATE, module = "wms", targetType = "purchase")
    public R<?> cancel(@PathVariable Long id) {
        purchaseService.cancel(id);
        return R.ok("取消成功");
    }
}
