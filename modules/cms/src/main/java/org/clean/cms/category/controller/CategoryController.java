package org.clean.cms.category.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.cms.category.dto.CategoryModifyDTO;
import org.clean.cms.category.dto.CategorySaveDTO;
import org.clean.cms.category.query.CategoryPageQuery;
import org.clean.cms.category.service.CategoryService;
import org.clean.cms.category.vo.CategoryVO;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("cms/category")
@RequiredArgsConstructor
@Tag(name = "文章分类管理")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("page")
    @Operation(summary = "分类-分页查询")
    @OperateType.Log(title = "分类-分页查询")
    public R<Page<CategoryVO>> page(Page<CategoryVO> page, CategoryPageQuery query) {
        Page<CategoryVO> result = categoryService.pageCategory(page, query);
        return R.ok(result);
    }

    @GetMapping("list")
    @Operation(summary = "分类-列表查询")
    public R<Iterable<CategoryVO>> list(CategoryPageQuery query) {
        Iterable<CategoryVO> result = categoryService.listCategory(query);
        return R.ok(result);
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取分类详情")
    public R<CategoryVO> detail(@PathVariable Long id) {
        CategoryVO categoryVO = categoryService.getCategoryById(id);
        return R.ok(categoryVO);
    }

    @PostMapping("save")
    @SaCheckPermission("cms:category:add")
    @Operation(summary = "添加分类")
    @OperateType.Log(title = "添加分类", operateType = OperateType.INSERT, module = "cms", targetType = "category")
    public R<?> save(@Valid @RequestBody CategorySaveDTO saveDTO) {
        categoryService.saveCategory(saveDTO);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("cms:category:update")
    @Operation(summary = "更新分类")
    @OperateType.Log(title = "更新分类", operateType = OperateType.UPDATE, module = "cms", targetType = "category")
    public R<?> update(@Valid @RequestBody CategoryModifyDTO modifyDTO) {
        categoryService.updateCategory(modifyDTO);
        return R.ok("更新成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:category:delete")
    @Operation(summary = "删除分类")
    @OperateType.Log(title = "删除分类", operateType = OperateType.DELETE, module = "cms", targetType = "category")
    public R<?> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.ok("删除成功");
    }

    @PostMapping("state/update")
    @SaCheckPermission("cms:category:update")
    @Operation(summary = "启用/禁用分类")
    @OperateType.Log(title = "启用/禁用分类", operateType = OperateType.UPDATE, module = "cms", targetType = "category")
    public R<?> changeState(
            @Parameter(description = "分类ID") @RequestParam Long id,
            @Parameter(description = "状态: 0-禁用, 1-启用") @RequestParam Integer state) {
        categoryService.updateState(id, state);
        return R.ok(state == 1 ? "分类已启用" : "分类已禁用");
    }

    @GetMapping("code/check")
    @Operation(summary = "检查分类编码是否存在")
    public R<Boolean> checkCode(
            @Parameter(description = "分类编码") @RequestParam String code,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        boolean exists = categoryService.checkCodeExists(code, excludeId);
        return R.ok(exists);
    }
}