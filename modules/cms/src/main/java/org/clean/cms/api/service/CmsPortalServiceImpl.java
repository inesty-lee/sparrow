package org.clean.cms.api.service;

import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.enums.ArticleStatusEnum;
import org.clean.cms.article.query.ArticlePageQuery;
import org.clean.cms.article.service.ArticleService;
import org.clean.cms.article.vo.ArticleVO;
import org.clean.cms.banner.entity.Banner;
import org.clean.cms.banner.service.BannerService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CmsPortalServiceImpl implements CmsPortalService {

    private final ArticleService articleService;
    private final BannerService bannerService;

    @Override
    public Map<String, Object> home(int topLimit, int recommendLimit, int latestLimit) {
        Map<String, Object> data = new HashMap<>();

        List<Banner> banners = bannerService.listByType("home");
        data.put("banners", banners);

        Page<Article> topPage = new Page<>(1, topLimit);
        Page<ArticleVO> topList = articleService.pageArticle(topPage,
                new ArticlePageQuery() {{
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                    setIsTop(1);
                }});
        data.put("topList", topList.getRecords());

        Page<Article> recPage = new Page<>(1, recommendLimit);
        Page<ArticleVO> recList = articleService.pageArticle(recPage,
                new ArticlePageQuery() {{
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                    setIsRecommend(1);
                }});
        data.put("recommendList", recList.getRecords());

        Page<Article> latestPage = new Page<>(1, latestLimit);
        Page<ArticleVO> latestList = articleService.pageArticle(latestPage,
                new ArticlePageQuery() {{
                    setStatus(ArticleStatusEnum.PUBLISHED.getValue());
                }});
        data.put("latestList", latestList.getRecords());

        return data;
    }
}
