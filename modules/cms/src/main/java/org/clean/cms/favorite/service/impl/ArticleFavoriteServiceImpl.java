package org.clean.cms.favorite.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.mapper.ArticleMapper;
import org.clean.cms.article.vo.ArticleVO;
import org.clean.cms.favorite.entity.ArticleFavorite;
import org.clean.cms.favorite.mapper.ArticleFavoriteMapper;
import org.clean.cms.favorite.service.ArticleFavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.clean.cms.article.entity.table.ArticleTableDef.ARTICLE;
import static org.clean.cms.favorite.entity.table.ArticleFavoriteTableDef.ARTICLE_FAVORITE;

@Service
@RequiredArgsConstructor
public class ArticleFavoriteServiceImpl implements ArticleFavoriteService {

    private final ArticleFavoriteMapper articleFavoriteMapper;
    private final ArticleMapper articleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFavorite(Long articleId, Long userId) {
        ArticleFavorite existing = ArticleFavorite.create()
                .where(ARTICLE_FAVORITE.ARTICLE_ID.eq(articleId))
                .and(ARTICLE_FAVORITE.USER_ID.eq(userId))
                .one();
        if (existing != null) {
            articleFavoriteMapper.deleteById(existing.getId());
        } else {
            ArticleFavorite favorite = ArticleFavorite.create();
            favorite.setArticleId(articleId);
            favorite.setUserId(userId);
            favorite.setCreateTime(LocalDateTime.now());
            articleFavoriteMapper.insert(favorite);
        }
    }

    @Override
    public boolean isFavorite(Long articleId, Long userId) {
        if (userId == null) return false;
        return ArticleFavorite.create()
                .where(ARTICLE_FAVORITE.ARTICLE_ID.eq(articleId))
                .and(ARTICLE_FAVORITE.USER_ID.eq(userId))
                .exists();
    }

    @Override
    public Page<ArticleVO> pageFavorite(Page<ArticleVO> page, Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .select(ARTICLE.ALL_COLUMNS)
                .from(ARTICLE)
                .leftJoin(ARTICLE_FAVORITE).on(ARTICLE.ID.eq(ARTICLE_FAVORITE.ARTICLE_ID))
                .where(ARTICLE_FAVORITE.USER_ID.eq(userId))
                .and(ARTICLE.STATUS.eq(1))
                .orderBy(ARTICLE_FAVORITE.CREATE_TIME.desc());

        Page<Article> articlePage = new Page<>(page.getPageNumber(), page.getPageSize());
        Page<Article> result = articleMapper.paginate(articlePage, qw);

        Page<ArticleVO> voPage = new Page<>(result.getPageNumber(), result.getPageSize(), result.getTotalRow());
        List<ArticleVO> voList = new ArrayList<>();
        for (Article article : result.getRecords()) {
            ArticleVO vo = new ArticleVO();
            BeanUtil.copyProperties(article, vo);
            voList.add(vo);
        }
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public long countByUserId(Long userId) {
        return ArticleFavorite.create()
                .where(ARTICLE_FAVORITE.USER_ID.eq(userId))
                .count();
    }
}
