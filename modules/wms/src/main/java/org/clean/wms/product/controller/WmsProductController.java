package org.clean.wms.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.wms.product.dto.WmsProductSaveDTO;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.query.WmsProductQuery;
import org.clean.wms.product.service.WmsProductService;
import org.clean.wms.product.vo.WmsProductVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/product")
@RequiredArgsConstructor
@Tag(name = "产品管理")
public class WmsProductController {

    private final WmsProductService productService;

    @GetMapping("page")
    @Operation(summary = "产品-分页查询")
    public R<Page<WmsProductVO>> page(Page<WmsProductVO> page, WmsProductQuery query) {
        return R.ok(productService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "产品-列表查询")
    public R<List<WmsProduct>> list(WmsProductQuery query) {
        return R.ok(productService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "产品-详情")
    public R<WmsProduct> detail(@PathVariable Serializable id) {
        return R.ok(productService.getById(id));
    }

    @GetMapping("{id}")
    @Operation(summary = "产品-详情(简写路径)")
    public R<WmsProduct> getById(@PathVariable Serializable id) {
        return R.ok(productService.getById(id));
    }

    @GetMapping("public/page")
    @Operation(summary = "产品-公开分页查询(首页使用)")
    @SaIgnore
    public R<Page<WmsProductVO>> publicPage(Page<WmsProductVO> page, WmsProductQuery query) {
        DataPermissionContextHolder.setSkip(true);
        try {
            return R.ok(productService.page(page, query));
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    @GetMapping("public/detail/{id}")
    @Operation(summary = "产品-公开详情(首页使用)")
    @SaIgnore
    public R<WmsProduct> publicDetail(@PathVariable Serializable id) {
        DataPermissionContextHolder.setSkip(true);
        try {
            return R.ok(productService.getById(id));
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    @GetMapping("public/pid/{pid}")
    @Operation(summary = "产品-通过PID获取详情(分享使用)")
    @SaIgnore
    public R<WmsProduct> publicDetailByPid(@PathVariable String pid) {
        DataPermissionContextHolder.setSkip(true);
        try {
            return R.ok(productService.getByPid(pid));
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    @PostMapping("save")
    @SaCheckPermission("wms:product:add")
    @Operation(summary = "产品-新增")
    @OperateType.Log(title = "产品-新增", operateType = OperateType.INSERT, module = "wms", targetType = "product")
    public R<?> save(@RequestBody WmsProductSaveDTO dto) {
        productService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:product:edit")
    @Operation(summary = "产品-修改")
    @OperateType.Log(title = "产品-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "product")
    public R<?> update(@RequestBody WmsProductSaveDTO dto) {
        productService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:product:delete")
    @Operation(summary = "产品-删除")
    @OperateType.Log(title = "产品-删除", operateType = OperateType.DELETE, module = "wms", targetType = "product")
    public R<?> delete(@PathVariable Serializable id) {
        productService.delete(id);
        return R.ok("删除成功");
    }

    @PostMapping("toggle/{id}")
    @SaCheckPermission("wms:product:edit")
    @Operation(summary = "产品-上下架切换")
    @OperateType.Log(title = "产品-上下架切换", operateType = OperateType.UPDATE, module = "wms", targetType = "product")
    public R<?> toggleStatus(@PathVariable Long id) {
        productService.toggleStatus(id);
        return R.ok("操作成功");
    }

    @PostMapping("online/{id}")
    @SaCheckPermission("wms:product:edit")
    @Operation(summary = "产品-上架")
    @OperateType.Log(title = "产品-上架", operateType = OperateType.UPDATE, module = "wms", targetType = "product")
    public R<?> online(@PathVariable Long id) {
        productService.online(id);
        return R.ok("上架成功");
    }

    @PostMapping("offline/{id}")
    @SaCheckPermission("wms:product:edit")
    @Operation(summary = "产品-下架")
    @OperateType.Log(title = "产品-下架", operateType = OperateType.UPDATE, module = "wms", targetType = "product")
    public R<?> offline(@PathVariable Long id) {
        productService.offline(id);
        return R.ok("下架成功");
    }
}
