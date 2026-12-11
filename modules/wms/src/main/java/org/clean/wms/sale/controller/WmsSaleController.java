package org.clean.wms.sale.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.sale.dto.WmsSaleSaveDTO;
import org.clean.wms.sale.entity.WmsSale;
import org.clean.wms.sale.query.WmsSaleQuery;
import org.clean.wms.sale.service.WmsSaleService;
import org.clean.wms.sale.vo.WmsSaleVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/sale")
@RequiredArgsConstructor
@Tag(name = "销售管理")
public class WmsSaleController {

    private final WmsSaleService saleService;

    @GetMapping("page")
    @Operation(summary = "销售单-分页查询")
    public R<Page<WmsSaleVO>> page(Page<WmsSaleVO> page, WmsSaleQuery query) {
        return R.ok(saleService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "销售单-列表查询")
    public R<List<WmsSale>> list(WmsSaleQuery query) {
        return R.ok(saleService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "销售单-详情")
    public R<WmsSaleVO> detail(@PathVariable Serializable id) {
        return R.ok(saleService.getDetailById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:sale:add")
    @Operation(summary = "销售单-新增")
    @OperateType.Log(title = "销售单-新增", operateType = OperateType.INSERT, module = "wms", targetType = "sale")
    public R<?> save(@RequestBody WmsSaleSaveDTO dto) {
        saleService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:sale:edit")
    @Operation(summary = "销售单-修改")
    @OperateType.Log(title = "销售单-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "sale")
    public R<?> update(@RequestBody WmsSaleSaveDTO dto) {
        saleService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:sale:delete")
    @Operation(summary = "销售单-删除")
    @OperateType.Log(title = "销售单-删除", operateType = OperateType.DELETE, module = "wms", targetType = "sale")
    public R<?> delete(@PathVariable Serializable id) {
        saleService.delete(id);
        return R.ok("删除成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("wms:sale:approve")
    @Operation(summary = "销售单-审核")
    @OperateType.Log(title = "销售单-审核", operateType = OperateType.UPDATE, module = "wms", targetType = "sale")
    public R<?> approve(@PathVariable Long id) {
        saleService.approve(id);
        return R.ok("审核成功");
    }

    @PostMapping("ship/{id}")
    @SaCheckPermission("wms:sale:ship")
    @Operation(summary = "销售单-发货")
    @OperateType.Log(title = "销售单-发货", operateType = OperateType.UPDATE, module = "wms", targetType = "sale")
    public R<?> ship(@PathVariable Long id) {
        saleService.ship(id);
        return R.ok("发货成功");
    }

    @PostMapping("cancel/{id}")
    @SaCheckPermission("wms:sale:approve")
    @Operation(summary = "销售单-取消")
    @OperateType.Log(title = "销售单-取消", operateType = OperateType.UPDATE, module = "wms", targetType = "sale")
    public R<?> cancel(@PathVariable Long id) {
        saleService.cancel(id);
        return R.ok("取消成功");
    }
}
