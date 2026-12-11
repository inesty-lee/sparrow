package org.clean.cms.banner.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.cms.banner.entity.Banner;
import org.clean.cms.banner.service.BannerService;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("cms/banner")
@RequiredArgsConstructor
@Tag(name = "轮播图管理")
public class BannerController {

    private final BannerService bannerService;

    @GetMapping("page")
    @Operation(summary = "Banner-分页查询")
    public R<Page<Banner>> page(Page<Banner> page) {
        return R.ok(bannerService.pageBanner(page));
    }

    @PostMapping("save")
    @SaCheckPermission("cms:banner:add")
    @Operation(summary = "Banner-新增修改")
    @OperateType.Log(title = "Banner-新增修改", operateType = OperateType.UPDATE, module = "cms", targetType = "banner")
    public R<?> save(@RequestBody Banner banner) {
        bannerService.saveBanner(banner);
        return R.ok("保存成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:banner:delete")
    @Operation(summary = "Banner-删除")
    @OperateType.Log(title = "Banner-删除", operateType = OperateType.DELETE, module = "cms", targetType = "banner")
    public R<?> delete(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return R.ok("删除成功");
    }
}
