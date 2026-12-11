package org.clean.wms.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.wms.product.dto.WmsCategorySaveDTO;
import org.clean.wms.product.entity.WmsCategory;
import org.clean.wms.product.query.WmsCategoryQuery;
import org.clean.wms.product.service.WmsCategoryService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/category")
@RequiredArgsConstructor
@Tag(name = "商品分类管理")
public class WmsCategoryController {

    private final WmsCategoryService categoryService;

    @GetMapping("page")
    @Operation(summary = "分类-分页查询")
    public R<Page<WmsCategory>> page(Page<WmsCategory> page, WmsCategoryQuery query) {
        return R.ok(categoryService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "分类-列表查询")
    public R<List<WmsCategory>> list(WmsCategoryQuery query) {
        return R.ok(categoryService.list(query));
    }

    @GetMapping("public/list")
    @Operation(summary = "分类-公开列表查询(首页使用)")
    @SaIgnore
    public R<List<WmsCategory>> publicList(WmsCategoryQuery query) {
        DataPermissionContextHolder.setSkip(true);
        try {
            return R.ok(categoryService.list(query));
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "分类-详情")
    public R<WmsCategory> detail(@PathVariable Serializable id) {
        return R.ok(categoryService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:category:add")
    @Operation(summary = "分类-新增")
    @OperateType.Log(title = "分类-新增", operateType = OperateType.INSERT, module = "wms", targetType = "category")
    public R<?> save(@RequestBody WmsCategorySaveDTO dto) {
        categoryService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:category:edit")
    @Operation(summary = "分类-修改")
    @OperateType.Log(title = "分类-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "category")
    public R<?> update(@RequestBody WmsCategorySaveDTO dto) {
        categoryService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:category:delete")
    @Operation(summary = "分类-删除")
    @OperateType.Log(title = "分类-删除", operateType = OperateType.DELETE, module = "wms", targetType = "category")
    public R<?> delete(@PathVariable Serializable id) {
        categoryService.delete(id);
        return R.ok("删除成功");
    }
}
