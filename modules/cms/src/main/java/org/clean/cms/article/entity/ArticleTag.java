package org.clean.cms.article.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 * 文章标签关联实体类
 */
@Data(staticConstructor = "create")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "cms_article_tag")
public class ArticleTag extends Model<ArticleTag> {

    /**
     * 主键ID
     */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 标签ID
     */
    private Long tagId;

}