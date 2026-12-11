package org.clean.cms.article.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.cms.article.dto.ArticleApprovalDTO;
import org.clean.cms.article.dto.ArticleModifyDTO;
import org.clean.cms.article.dto.ArticleSaveDTO;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.query.ArticlePageQuery;
import org.clean.cms.article.service.ArticleService;
import org.clean.cms.article.vo.ArticleVO;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

/**
 * 文章管理控制器
 */
@RestController
@RequestMapping("cms/article")
@RequiredArgsConstructor
@Tag(name = "文章管理")
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping("page")
    @Operation(summary = "文章-分页查询")
    @OperateType.Log(title = "文章-分页查询")
    public R<Page<ArticleVO>> page(Page<Article> page, ArticlePageQuery query) {
        Page<ArticleVO> result = articleService.pageArticle(page, query);
        return R.ok(result);
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取文章详情")
    public R<ArticleVO> detail(@PathVariable Long id) {
        ArticleVO articleVO = articleService.getArticleById(id);
        return R.ok(articleVO);
    }

    @PostMapping("save")
    @SaCheckPermission("cms:article:add")
    @Operation(summary = "新增文章")
    @OperateType.Log(title = "新增文章", operateType = OperateType.INSERT, module = "cms", targetType = "article")
    public R<?> save(@Valid @RequestBody ArticleSaveDTO dto) {
        articleService.saveArticle(dto);
        return R.ok("新增成功");
    }

    @PostMapping("update")
    @SaCheckPermission("cms:article:update")
    @Operation(summary = "修改文章")
    @OperateType.Log(title = "修改文章", operateType = OperateType.UPDATE, module = "cms", targetType = "article")
    public R<?> update(@Valid @RequestBody ArticleModifyDTO dto) {
        articleService.updateArticle(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:article:delete")
    @Operation(summary = "删除文章")
    @OperateType.Log(title = "删除文章", operateType = OperateType.DELETE, module = "cms", targetType = "article")
    public R<?> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return R.ok("删除成功");
    }

    @PostMapping("status/update")
    @SaCheckPermission("cms:article:offline")
    @Operation(summary = "发布/下架文章")
    @OperateType.Log(title = "发布/下架文章", operateType = OperateType.UPDATE, module = "cms", targetType = "article")
    public R<?> updateStatus(
            @Parameter(description = "文章ID") @RequestParam Long id,
            @Parameter(description = "状态: 0-草稿, 1-已发布, 2-已下架") @RequestParam Integer status) {
        articleService.updateStatus(id, status);
        String msg = switch (status) {
            case 1 -> "文章已发布";
            case 2 -> "文章已下架";
            default -> "操作成功";
        };
        return R.ok(msg);
    }

    @PostMapping("top/update")
    @SaCheckPermission("cms:article:update")
    @Operation(summary = "设置置顶状态")
    @OperateType.Log(title = "设置置顶状态", operateType = OperateType.UPDATE, module = "cms", targetType = "article")
    public R<?> updateTop(
            @Parameter(description = "文章ID") @RequestParam Long id,
            @Parameter(description = "是否置顶: 0-否, 1-是") @RequestParam Integer isTop) {
        articleService.updateTop(id, isTop);
        return R.ok(isTop == 1 ? "文章已置顶" : "已取消置顶");
    }

    @PostMapping("recommend/update")
    @SaCheckPermission("cms:article:update")
    @Operation(summary = "设置推荐状态")
    @OperateType.Log(title = "设置推荐状态", operateType = OperateType.UPDATE, module = "cms", targetType = "article")
    public R<?> updateRecommend(
            @Parameter(description = "文章ID") @RequestParam Long id,
            @Parameter(description = "是否推荐: 0-否, 1-是") @RequestParam Integer isRecommend) {
        articleService.updateRecommend(id, isRecommend);
        return R.ok(isRecommend == 1 ? "文章已推荐" : "已取消推荐");
    }

    @PostMapping("submit-approval")
    @SaCheckPermission("cms:article:publish")
    @Operation(summary = "发起文章发布审批")
    @OperateType.Log(title = "发起文章发布审批", operateType = OperateType.INSERT, module = "cms", targetType = "article")
    public R<?> submitApproval(@Valid @RequestBody ArticleApprovalDTO dto) {
        articleService.submitApproval(dto);
        return R.ok("审批已发起");
    }
}