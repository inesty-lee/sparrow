package org.clean.cms.page.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.cms.page.entity.CmsPage;
import org.clean.cms.page.service.CmsPageService;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("cms/page")
@RequiredArgsConstructor
@Tag(name = "单页面管理")
public class CmsPageController {

    private final CmsPageService cmsPageService;

    @GetMapping("page")
    @Operation(summary = "单页面-分页查询")
    public R<Page<CmsPage>> page(Page<CmsPage> page,
                                  @RequestParam(required = false) String title,
                                  @RequestParam(required = false) Integer status) {
        return R.ok(cmsPageService.pageCmsPage(page, title, status));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "单页面-详情")
    public R<CmsPage> detail(@PathVariable Long id) {
        return R.ok(cmsPageService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("cms:page:add")
    @Operation(summary = "单页面-新增修改")
    @OperateType.Log(title = "单页面-新增修改", operateType = OperateType.UPDATE, module = "cms", targetType = "page")
    public R<?> save(@RequestBody CmsPage cmsPage) {
        cmsPageService.saveCmsPage(cmsPage);
        return R.ok("保存成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:page:delete")
    @Operation(summary = "单页面-删除")
    @OperateType.Log(title = "单页面-删除", operateType = OperateType.DELETE, module = "cms", targetType = "page")
    public R<?> delete(@PathVariable Long id) {
        cmsPageService.deleteCmsPage(id);
        return R.ok("删除成功");
    }
}
