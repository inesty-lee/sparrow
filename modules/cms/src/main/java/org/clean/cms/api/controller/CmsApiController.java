package org.clean.cms.api.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.cms.api.service.CmsPortalService;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.enums.ArticleStatusEnum;
import org.clean.cms.article.service.ArticleService;
import org.clean.cms.article.vo.ArticleVO;
import org.clean.cms.banner.entity.Banner;
import org.clean.cms.banner.service.BannerService;
import org.clean.cms.category.service.CategoryService;
import org.clean.cms.category.vo.CategoryVO;
import org.clean.cms.comment.dto.CommentSaveDTO;
import org.clean.cms.comment.service.CommentService;
import org.clean.cms.comment.vo.CommentVO;
import org.clean.cms.favorite.service.ArticleFavoriteService;
import org.clean.cms.friendlink.entity.FriendLink;
import org.clean.cms.friendlink.service.FriendLinkService;
import org.clean.cms.page.entity.CmsPage;
import org.clean.cms.page.service.CmsPageService;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/cms")
@RequiredArgsConstructor
@Tag(name = "CMS公开接口")
public class CmsApiController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final BannerService bannerService;
    private final FriendLinkService friendLinkService;
    private final CmsPageService cmsPageService;
    private final ArticleFavoriteService articleFavoriteService;
    private final CmsPortalService cmsPortalService;

    @GetMapping("article/page")
    @Operation(summary = "公开-文章分页查询（仅已发布）")
    public R<Page<ArticleVO>> page(Page<Article> page,
                                    @RequestParam(required = false) String title,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) Long tagId) {
        Page<ArticleVO> result = articleService.pageArticle(page,
                new org.clean.cms.article.query.ArticlePageQuery() {{
                    setTitle(title);
                    setCategoryId(categoryId);
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                }});
        return R.ok(result);
    }

    @GetMapping("article/detail/{id}")
    @Operation(summary = "公开-文章详情")
    public R<ArticleVO> detail(@PathVariable Long id) {
        ArticleVO vo = articleService.getPublishedArticleById(id);
        if (vo == null) {
            return R.fail("文章不存在或未发布");
        }
        articleService.incrementViewCount(id);
        return R.ok(vo);
    }

    @GetMapping("article/recommend")
    @Operation(summary = "公开-推荐文章列表")
    public R<List<ArticleVO>> recommend(@RequestParam(defaultValue = "5") int limit) {
        Page<Article> page = new Page<>(1, limit);
        Page<ArticleVO> result = articleService.pageArticle(page,
                new org.clean.cms.article.query.ArticlePageQuery() {{
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                    setIsRecommend(1);
                }});
        return R.ok(result.getRecords());
    }

    @GetMapping("article/top")
    @Operation(summary = "公开-置顶文章列表")
    public R<List<ArticleVO>> top(@RequestParam(defaultValue = "3") int limit) {
        Page<Article> page = new Page<>(1, limit);
        Page<ArticleVO> result = articleService.pageArticle(page,
                new org.clean.cms.article.query.ArticlePageQuery() {{
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                    setIsTop(1);
                }});
        return R.ok(result.getRecords());
    }

    @GetMapping("article/home")
    @Operation(summary = "公开-首页数据")
    public R<java.util.Map<String, Object>> home(
            @RequestParam(defaultValue = "3") int topLimit,
            @RequestParam(defaultValue = "5") int recommendLimit,
            @RequestParam(defaultValue = "10") int latestLimit) {
        return R.ok(cmsPortalService.home(topLimit, recommendLimit, latestLimit));
    }

    @GetMapping("category/list")
    @Operation(summary = "公开-分类列表")
    public R<Iterable<CategoryVO>> categoryList() {
        Iterable<CategoryVO> result = categoryService.listCategory(
                new org.clean.cms.category.query.CategoryPageQuery() {{
                    setStatus(1);
                }});
        return R.ok(result);
    }

    @GetMapping("comment/page")
    @Operation(summary = "公开-评论列表")
    public R<Page<CommentVO>> commentPage(Page<CommentVO> page, @RequestParam Long articleId) {
        return R.ok(commentService.pageComment(page, articleId, 1));
    }

    @PostMapping("comment/save")
    @Operation(summary = "公开-发表评论")
    public R<?> commentSave(@Valid @RequestBody CommentSaveDTO dto) {
        commentService.saveComment(dto);
        return R.ok("评论成功");
    }

    @GetMapping("comment/count/{articleId}")
    @Operation(summary = "公开-评论数")
    public R<Long> commentCount(@PathVariable Long articleId) {
        return R.ok(commentService.countByArticleId(articleId));
    }

    @GetMapping("banner/list")
    @Operation(summary = "公开-轮播图列表")
    public R<List<Banner>> bannerList(@RequestParam(defaultValue = "home") String type) {
        return R.ok(bannerService.listByType(type));
    }

    @GetMapping("friendlink/list")
    @Operation(summary = "公开-友情链接")
    public R<List<FriendLink>> friendLinkList() {
        return R.ok(friendLinkService.listEnabled());
    }

    @GetMapping("page/{slug}")
    @Operation(summary = "公开-单页面")
    public R<CmsPage> pageBySlug(@PathVariable String slug) {
        CmsPage page = cmsPageService.getBySlug(slug);
        if (page == null) {
            return R.fail("页面不存在");
        }
        return R.ok(page);
    }

    @PostMapping("article/like/{id}")
    @Operation(summary = "公开-点赞文章")
    public R<?> likeArticle(@PathVariable Long id) {
        articleService.incrementLikeCount(id);
        return R.ok("点赞成功");
    }

    @PostMapping("favorite/toggle/{articleId}")
    @Operation(summary = "公开-切换收藏")
    public R<?> toggleFavorite(@PathVariable Long articleId) {
        SessionUser user = AuthContextHolder.getUser();
        if (user == null) {
            return R.fail("请先登录");
        }
        articleFavoriteService.toggleFavorite(articleId, user.getUserId());
        return R.ok("操作成功");
    }

    @GetMapping("favorite/check/{articleId}")
    @Operation(summary = "公开-检查是否收藏")
    public R<Boolean> checkFavorite(@PathVariable Long articleId) {
        SessionUser user = AuthContextHolder.getUser();
        boolean isFav = articleFavoriteService.isFavorite(articleId, user != null ? user.getUserId() : null);
        return R.ok(isFav);
    }

    @GetMapping("favorite/page")
    @Operation(summary = "公开-收藏列表")
    public R<Page<ArticleVO>> favoritePage(Page<ArticleVO> page) {
        SessionUser user = AuthContextHolder.getUser();
        if (user == null) {
            return R.fail("请先登录");
        }
        return R.ok(articleFavoriteService.pageFavorite(page, user.getUserId()));
    }

    @GetMapping("favorite/count")
    @Operation(summary = "公开-收藏数")
    public R<Long> favoriteCount() {
        SessionUser user = AuthContextHolder.getUser();
        if (user == null) {
            return R.ok(0L);
        }
        return R.ok(articleFavoriteService.countByUserId(user.getUserId()));
    }
}
