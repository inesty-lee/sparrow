package org.clean.cms.favorite.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.article.vo.ArticleVO;

public interface ArticleFavoriteService {

    void toggleFavorite(Long articleId, Long userId);

    boolean isFavorite(Long articleId, Long userId);

    Page<ArticleVO> pageFavorite(Page<ArticleVO> page, Long userId);

    long countByUserId(Long userId);
}
