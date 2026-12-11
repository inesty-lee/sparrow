package org.clean.cms.article.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.article.dto.ArticleApprovalDTO;
import org.clean.cms.article.dto.ArticleModifyDTO;
import org.clean.cms.article.dto.ArticleSaveDTO;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.entity.ArticleTag;
import org.clean.cms.article.enums.ArticleStatusEnum;
import org.clean.cms.article.mapper.ArticleMapper;
import org.clean.cms.article.query.ArticlePageQuery;
import org.clean.cms.article.service.ArticleService;
import org.clean.cms.article.vo.ArticleVO;
import org.clean.cms.category.entity.Category;
import org.clean.cms.comment.entity.Comment;
import org.clean.cms.tag.entity.Tag;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.XssUtil;
import org.clean.system.workflow.dto.StartApprovalDTO;
import org.clean.system.workflow.service.WfInstanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.clean.cms.article.entity.table.ArticleTableDef.ARTICLE;
import static org.clean.cms.article.entity.table.ArticleTagTableDef.ARTICLE_TAG;
import static org.clean.cms.category.entity.table.CategoryTableDef.CATEGORY;
import static org.clean.cms.comment.entity.table.CommentTableDef.COMMENT;
import static org.clean.cms.tag.entity.table.TagTableDef.TAG;

/**
 * 文章服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper mapper;
    private final WfInstanceService wfInstanceService;

    @Override
    public Page<ArticleVO> pageArticle(Page<Article> page, ArticlePageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(ARTICLE.ALL_COLUMNS)
                .from(ARTICLE)
                .where(ARTICLE.DELETED.eq(0));

        // 动态查询条件
        if (StrUtil.isNotBlank(query.getTitle())) {
            queryWrapper.and(ARTICLE.TITLE.like(query.getTitle()));
        }
        if (StrUtil.isNotBlank(query.getAuthor())) {
            queryWrapper.and(ARTICLE.AUTHOR.like(query.getAuthor()));
        }
        if (query.getCategoryId() != null) {
            queryWrapper.and(ARTICLE.CATEGORY_ID.eq(query.getCategoryId()));
        }
        if (query.getStatus() != null) {
            queryWrapper.and(ARTICLE.STATUS.eq(query.getStatus()));
        }
        if (query.getIsTop() != null) {
            queryWrapper.and(ARTICLE.IS_TOP.eq(query.getIsTop()));
        }
        if (query.getIsRecommend() != null) {
            queryWrapper.and(ARTICLE.IS_RECOMMEND.eq(query.getIsRecommend()));
        }

        queryWrapper.orderBy(ARTICLE.IS_TOP.desc(), ARTICLE.SORT_ORDER.desc(), ARTICLE.CREATE_TIME.desc());

        Page<Article> articlePage = mapper.paginate(page, queryWrapper);

        // 转换为VO（批量查询优化）
        Page<ArticleVO> voPage = new Page<>(articlePage.getPageNumber(), articlePage.getPageSize(), articlePage.getTotalRow());
        List<ArticleVO> voList = convertToVOList(articlePage.getRecords());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public ArticleVO getArticleById(Long id) {
        Article article = mapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        return convertToVO(article);
    }

    @Override
    public ArticleVO getPublishedArticleById(Long id) {
        Article article = mapper.selectOneById(id);
        // 仅公开接口使用：不存在或未发布一律返回 null，由调用方决定提示
        if (article == null || !ArticleStatusEnum.PUBLISHED.getValue().equals(article.getStatus())) {
            return null;
        }
        return convertToVO(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveArticle(ArticleSaveDTO dto) {
        Article article = Article.create();
        BeanUtil.copyProperties(dto, article);

        // 富文本内容 XSS 清洗
        article.setContent(XssUtil.cleanRichText(article.getContent()));

        // 设置默认值
        article.setStatus(ArticleStatusEnum.DRAFT.getValue());
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setIsTop(0);
        article.setIsRecommend(0);
        if (article.getSortOrder() == null) {
            article.setSortOrder(0);
        }

        mapper.insert(article);

        // 保存标签关联
        saveArticleTags(article.getId(), dto.getTagIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArticle(ArticleModifyDTO dto) {
        Article article = mapper.selectOneById(dto.getId());
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        BeanUtil.copyProperties(dto, article, "id");
        // 富文本内容 XSS 清洗
        article.setContent(XssUtil.cleanRichText(article.getContent()));
        article.updateById();
        // 更新标签关联
        deleteArticleTags(article.getId());
        saveArticleTags(article.getId(), dto.getTagIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInstanceId(Long articleId, Long instanceId) {
        Article article = mapper.selectOneById(articleId);
        if (article == null) {
            return;
        }
        article.setInstanceId(instanceId);
        article.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        Article article = mapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        // 删除标签关联
        deleteArticleTags(id);
        // 删除文章
        mapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Article article = mapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        article.setStatus(status);
        if (ArticleStatusEnum.PUBLISHED.getValue().equals(status)) {
            article.setPublishTime(LocalDateTime.now());
        }
        article.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTop(Long id, Integer isTop) {
        Article article = mapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        article.setIsTop(isTop);
        article.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRecommend(Long id, Integer isRecommend) {
        Article article = mapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        article.setIsRecommend(isRecommend);
        article.updateById();
    }

    /**
     * 批量转换为VO（避免N+1查询）
     */
    private List<ArticleVO> convertToVOList(List<Article> articles) {
        if (articles == null || articles.isEmpty()) {
            return new ArrayList<>();
        }

        // 收集所有分类ID
        Set<Long> categoryIds = articles.stream()
                .map(Article::getCategoryId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        // 收集所有文章ID
        List<Long> articleIds = articles.stream()
                .map(Article::getId)
                .collect(Collectors.toList());

        // 批量查询分类
        Map<Long, String> categoryNameMap = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            List<Category> categories = Category.create()
                    .select(CATEGORY.ID, CATEGORY.NAME)
                    .where(CATEGORY.ID.in(categoryIds))
                    .listAs(Category.class);
            categoryNameMap = categories.stream()
                    .collect(Collectors.toMap(Category::getId, Category::getName));
        }

        // 批量查询标签
        Map<Long, List<Tag>> articleTagMap = new HashMap<>();
        if (!articleIds.isEmpty()) {
            List<ArticleTag> articleTags = ArticleTag.create()
                    .select(ARTICLE_TAG.ARTICLE_ID, ARTICLE_TAG.TAG_ID)
                    .where(ARTICLE_TAG.ARTICLE_ID.in(articleIds))
                    .listAs(ArticleTag.class);

            if (!articleTags.isEmpty()) {
                Set<Long> tagIds = articleTags.stream()
                        .map(ArticleTag::getTagId)
                        .collect(Collectors.toSet());

                List<Tag> tags = Tag.create()
                        .select(TAG.ID, TAG.NAME)
                        .where(TAG.ID.in(tagIds))
                        .and(TAG.DELETED.eq(0))
                        .listAs(Tag.class);

                Map<Long, Tag> tagMap = tags.stream()
                        .collect(Collectors.toMap(Tag::getId, t -> t));

                for (ArticleTag at : articleTags) {
                    Tag tag = tagMap.get(at.getTagId());
                    if (tag != null) {
                        articleTagMap.computeIfAbsent(at.getArticleId(), k -> new ArrayList<>()).add(tag);
                    }
                }
            }
        }

        Map<Long, Long> commentCountMap = new HashMap<>();
        if (!articleIds.isEmpty()) {
            List<Comment> comments = Comment.create()
                    .select(COMMENT.ARTICLE_ID, COMMENT.ID)
                    .where(COMMENT.ARTICLE_ID.in(articleIds))
                    .and(COMMENT.STATUS.eq(1))
                    .listAs(Comment.class);
            for (Comment c : comments) {
                commentCountMap.merge(c.getArticleId(), 1L, Long::sum);
            }
        }

        // 转换
        Map<Long, String> finalCategoryNameMap = categoryNameMap;
        return articles.stream().map(article -> {
            ArticleVO vo = new ArticleVO();
            BeanUtil.copyProperties(article, vo);

            // 设置状态描述
            ArticleStatusEnum statusEnum = ArticleStatusEnum.fromValue(article.getStatus());
            if (statusEnum != null) {
                vo.setStatusDesc(statusEnum.getDesc());
            }

            // 设置分类名称
            if (article.getCategoryId() != null) {
                vo.setCategoryName(finalCategoryNameMap.get(article.getCategoryId()));
            }

            // 设置标签
            List<Tag> articleTags = articleTagMap.getOrDefault(article.getId(), new ArrayList<>());
            vo.setTagIds(articleTags.stream().map(Tag::getId).collect(Collectors.toList()));
            vo.setTagNames(articleTags.stream().map(Tag::getName).collect(Collectors.toList()));

            vo.setCommentCount(commentCountMap.getOrDefault(article.getId(), 0L));

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 单个转换为VO（用于详情查询）
     */
    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtil.copyProperties(article, vo);

        // 设置状态描述
        ArticleStatusEnum statusEnum = ArticleStatusEnum.fromValue(article.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }

        // 查询分类名称
        if (article.getCategoryId() != null) {
            Category category = Category.create()
                    .select(CATEGORY.NAME)
                    .where(CATEGORY.ID.eq(article.getCategoryId()))
                    .oneAs(Category.class);
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        // 查询标签列表
        List<Tag> tags = Tag.create()
                .select(TAG.ID, TAG.NAME)
                .leftJoin(ARTICLE_TAG).on(TAG.ID.eq(ARTICLE_TAG.TAG_ID))
                .where(ARTICLE_TAG.ARTICLE_ID.eq(article.getId()))
                .and(TAG.DELETED.eq(0))
                .listAs(Tag.class);

        if (!tags.isEmpty()) {
            vo.setTagIds(tags.stream().map(Tag::getId).collect(Collectors.toList()));
            vo.setTagNames(tags.stream().map(Tag::getName).collect(Collectors.toList()));
        } else {
            vo.setTagIds(new ArrayList<>());
            vo.setTagNames(new ArrayList<>());
        }

        long commentCount = Comment.create()
                .where(COMMENT.ARTICLE_ID.eq(article.getId()))
                .and(COMMENT.STATUS.eq(1))
                .count();
        vo.setCommentCount(commentCount);

        return vo;
    }

    /**
     * 保存文章标签关联
     */
    private void saveArticleTags(Long articleId, List<Long> tagIds) {
        if (tagIds != null && !tagIds.isEmpty()) {
            List<ArticleTag> articleTags = tagIds.stream()
                    .map(tagId -> ArticleTag.create().setArticleId(articleId).setTagId(tagId))
                    .toList();
            for (ArticleTag articleTag : articleTags) {
                articleTag.save();
            }
        }
    }

    /**
     * 删除文章标签关联
     */
    private void deleteArticleTags(Long articleId) {
        ArticleTag.create().where(ArticleTag::getArticleId).eq(articleId).remove();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApproval(ArticleApprovalDTO dto) {
        Article article = mapper.selectOneById(dto.getArticleId());
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        if (!ArticleStatusEnum.DRAFT.getValue().equals(article.getStatus()) 
                && !ArticleStatusEnum.APPROVAL_REJECTED.getValue().equals(article.getStatus())) {
            throw new BusinessException("只有草稿或审批拒绝的文章可以发起审批");
        }

        // 发起审批流程
        StartApprovalDTO startDto = new StartApprovalDTO();
        startDto.setTemplateId(dto.getTemplateId());
        startDto.setBizId(dto.getArticleId());
        startDto.setBizType("article_publish"); // 固定为文章发布审批
        startDto.setTitle(dto.getTitle() != null ? dto.getTitle() : "文章发布审批：" + article.getTitle());
        Long instanceId = wfInstanceService.start(startDto);

        // 更新文章状态为待审批
        article.setStatus(ArticleStatusEnum.PENDING_APPROVAL.getValue());
        article.setInstanceId(instanceId);
        article.updateById();

        log.info("文章发起审批：articleId={}, instanceId={}", dto.getArticleId(), instanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalPassed(Long articleId) {
        Article article = mapper.selectOneById(articleId);
        if (article == null) {
            log.warn("审批通过回调：文章不存在, articleId={}", articleId);
            return;
        }
        article.setStatus(ArticleStatusEnum.PUBLISHED.getValue());
        article.setPublishTime(LocalDateTime.now());
        article.updateById();
        log.info("文章审批通过，已发布：articleId={}", articleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalRejected(Long articleId) {
        Article article = mapper.selectOneById(articleId);
        if (article == null) {
            log.warn("审批拒绝回调：文章不存在, articleId={}", articleId);
            return;
        }
        article.setStatus(ArticleStatusEnum.APPROVAL_REJECTED.getValue());
        article.updateById();
        log.info("文章审批被拒绝：articleId={}", articleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalCancelled(Long articleId) {
        Article article = mapper.selectOneById(articleId);
        if (article == null) {
            log.warn("审批撤回回调：文章不存在, articleId={}", articleId);
            return;
        }
        article.setStatus(ArticleStatusEnum.DRAFT.getValue());
        article.setInstanceId(null);
        article.updateById();
        log.info("文章审批已撤回，恢复为草稿：articleId={}", articleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        Article article = mapper.selectOneById(id);
        if (article == null) return;
        article.setViewCount((article.getViewCount() == null ? 0 : article.getViewCount()) + 1);
        article.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementLikeCount(Long id) {
        Article article = mapper.selectOneById(id);
        if (article == null) return;
        article.setLikeCount((article.getLikeCount() == null ? 0 : article.getLikeCount()) + 1);
        article.updateById();
    }
}