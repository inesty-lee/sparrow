package org.clean.cms.comment.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long articleId;
    private Long parentId;
    private String content;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Integer status;
    private String statusDesc;
    private Integer likeCount;
    private LocalDateTime createTime;
    private List<CommentVO> children;
}
