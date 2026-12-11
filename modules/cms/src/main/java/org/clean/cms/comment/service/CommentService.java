package org.clean.cms.comment.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.comment.dto.CommentSaveDTO;
import org.clean.cms.comment.vo.CommentVO;

public interface CommentService {

    Page<CommentVO> pageComment(Page<CommentVO> page, Long articleId, Integer status);

    void saveComment(CommentSaveDTO dto);

    void deleteComment(Long id);

    void approve(Long id);

    void reject(Long id);

    /**
     * 统计文章已审核通过的评论数
     */
    long countByArticleId(Long articleId);
}
