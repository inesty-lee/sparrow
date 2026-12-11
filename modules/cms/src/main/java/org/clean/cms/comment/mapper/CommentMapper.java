package org.clean.cms.comment.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.cms.comment.entity.Comment;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
