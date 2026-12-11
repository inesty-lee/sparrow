package org.clean.cms.article.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章分页查询参数
 */
@Data
@Schema(description = "文章分页查询参数")
public class ArticlePageQuery {

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "文章作者")
    private String author;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "状态: 0-草稿, 1-已发布, 2-已下架")
    private Integer status;

    @Schema(description = "是否置顶: 0-否, 1-是")
    private Integer isTop;

    @Schema(description = "是否推荐: 0-否, 1-是")
    private Integer isRecommend;
}