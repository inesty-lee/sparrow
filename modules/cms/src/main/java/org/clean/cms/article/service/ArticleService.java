package org.clean.cms.article.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.article.dto.ArticleApprovalDTO;
import org.clean.cms.article.dto.ArticleModifyDTO;
import org.clean.cms.article.dto.ArticleSaveDTO;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.query.ArticlePageQuery;
import org.clean.cms.article.vo.ArticleVO;

/**
 * 文章服务接口
 */
public interface ArticleService {

    /**
     * 分页查询文章
     */
    Page<ArticleVO> pageArticle(Page<Article> page, ArticlePageQuery query);

    /**
     * 获取文章详情
     */
    ArticleVO getArticleById(Long id);

    /**
     * 获取已发布的文章详情（公开接口用），不存在或未发布返回 null
     */
    ArticleVO getPublishedArticleById(Long id);

    /**
     * 驳回后重新发起审批：更新文章关联的流程实例ID
     */
    void updateInstanceId(Long articleId, Long instanceId);

    /**
     * 新增文章
     */
    void saveArticle(ArticleSaveDTO dto);

    /**
     * 修改文章
     */
    void updateArticle(ArticleModifyDTO dto);

    /**
     * 删除文章
     */
    void deleteArticle(Long id);

    /**
     * 发布/下架文章
     */
    void updateStatus(Long id, Integer status);

    /**
     * 设置置顶状态
     */
    void updateTop(Long id, Integer isTop);

    /**
     * 设置推荐状态
     */
    void updateRecommend(Long id, Integer isRecommend);

    /**
     * 发起文章发布审批
     */
    void submitApproval(ArticleApprovalDTO dto);

    /**
     * 审批通过回调
     */
    void onApprovalPassed(Long articleId);

    /**
     * 审批拒绝回调
     */
    void onApprovalRejected(Long articleId);

    /**
     * 审批撤回回调
     */
    void onApprovalCancelled(Long articleId);

    /**
     * 增加浏览量
     */
    void incrementViewCount(Long id);

    /**
     * 增加点赞数
     */
    void incrementLikeCount(Long id);
}