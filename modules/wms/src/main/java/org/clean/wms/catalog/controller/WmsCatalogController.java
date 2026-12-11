package org.clean.wms.catalog.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.catalog.service.WmsCatalogService;
import org.clean.wms.catalog.vo.CatalogCategoryVO;
import org.clean.wms.catalog.vo.CatalogProductDetailVO;
import org.clean.wms.catalog.vo.CatalogProductVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 对外产品目录（公开接口，无需登录）。
 * <p>只返回已上架商品，且不暴露成本、库存、供应商等内部字段。
 */
@RestController
@RequestMapping("/api/open/v1/catalog")
@RequiredArgsConstructor
@Tag(name = "公开产品目录")
public class WmsCatalogController {

    private final WmsCatalogService catalogService;

    @GetMapping("products")
    @Operation(summary = "商品列表（仅已上架）")
    public R<Page<CatalogProductVO>> products(@RequestParam(defaultValue = "1") int pageNumber,
                                              @RequestParam(defaultValue = "12") int pageSize,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) String keyword) {
        return R.ok(catalogService.pageProducts(pageNumber, pageSize, categoryId, keyword));
    }

    @GetMapping("products/{id}")
    @Operation(summary = "商品详情（仅已上架）")
    public R<CatalogProductDetailVO> product(@PathVariable Long id) {
        return R.ok(catalogService.getProduct(id));
    }

    @GetMapping("categories")
    @Operation(summary = "商品分类")
    public R<List<CatalogCategoryVO>> categories() {
        return R.ok(catalogService.listCategories());
    }
}
