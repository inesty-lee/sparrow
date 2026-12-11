package org.clean.cms.comment.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.comment.dto.CommentSaveDTO;
import org.clean.cms.comment.entity.Comment;
import org.clean.cms.comment.enums.CommentStatusEnum;
import org.clean.cms.comment.mapper.CommentMapper;
import org.clean.cms.comment.service.CommentService;
import org.clean.cms.comment.vo.CommentVO;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.clean.cms.comment.entity.table.CommentTableDef.COMMENT;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public Page<CommentVO> pageComment(Page<CommentVO> page, Long articleId, Integer status) {
        QueryWrapper qw = QueryWrapper.create()
                .select(COMMENT.ALL_COLUMNS)
                .from(COMMENT)
                .where(COMMENT.ARTICLE_ID.eq(articleId, articleId != null))
                .and(COMMENT.PARENT_ID.eq(0L, articleId != null))
                .orderBy(COMMENT.CREATE_TIME.desc());

        if (status != null) {
            qw.and(COMMENT.STATUS.eq(status));
        }

        Page<Comment> entityPage = new Page<>(page.getPageNumber(), page.getPageSize());
        Page<Comment> commentPage = commentMapper.paginate(entityPage, qw);
        Page<CommentVO> voPage = new Page<>(commentPage.getPageNumber(), commentPage.getPageSize(), commentPage.getTotalRow());

        List<CommentVO> voList = commentPage.getRecords().stream().map(c -> {
            CommentVO vo = BeanUtil.copyProperties(c, CommentVO.class);
            vo.setStatusDesc(CommentStatusEnum.APPROVED.getValue().equals(c.getStatus()) ? "已通过"
                    : CommentStatusEnum.PENDING.getValue().equals(c.getStatus()) ? "待审核" : "已拒绝");

            List<Comment> children = Comment.create()
                    .where(COMMENT.PARENT_ID.eq(c.getId()))
                    .and(COMMENT.STATUS.eq(CommentStatusEnum.APPROVED.getValue()))
                    .orderBy(COMMENT.CREATE_TIME.asc())
                    .list();
            vo.setChildren(children.stream().map(ch -> {
                CommentVO childVo = BeanUtil.copyProperties(ch, CommentVO.class);
                childVo.setStatusDesc("已通过");
                return childVo;
            }).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveComment(CommentSaveDTO dto) {
        Comment comment = Comment.create();
        comment.setArticleId(dto.getArticleId());
        comment.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus(CommentStatusEnum.APPROVED.getValue());
        comment.setCreateTime(LocalDateTime.now());

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                comment.setUserId(user.getUserId());
                comment.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                comment.setUserAvatar(user.getAvatar());
            }
        } catch (Exception ignored) {
        }

        if (comment.getUserName() == null) {
            comment.setUserName("匿名用户");
        }

        commentMapper.insert(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectOneById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        Comment.create().where(COMMENT.PARENT_ID.eq(id)).remove();
        commentMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        Comment comment = commentMapper.selectOneById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setStatus(CommentStatusEnum.APPROVED.getValue());
        comment.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id) {
        Comment comment = commentMapper.selectOneById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setStatus(CommentStatusEnum.REJECTED.getValue());
        comment.updateById();
    }

    @Override
    public long countByArticleId(Long articleId) {
        return Comment.create()
                .where(COMMENT.ARTICLE_ID.eq(articleId))
                .and(COMMENT.STATUS.eq(CommentStatusEnum.APPROVED.getValue()))
                .count();
    }
}
