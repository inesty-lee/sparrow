package org.clean.cms.comment.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data(staticConstructor = "create")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Table(value = "cms_comment")
public class Comment extends Model<Comment> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long articleId;

    private Long parentId;

    private String content;

    private Long userId;

    private String userName;

    private String userAvatar;

    private String ip;

    private Integer status;

    private Integer likeCount;

    private LocalDateTime createTime;
}
