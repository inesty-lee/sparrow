package org.clean.cms.category.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.common.core.BaseEntity;

/**
 * 文章分类实体类
 */
@Data(staticConstructor = "create")
@EqualsAndHashCode(callSuper = true)
@Table(value = "cms_category")
@Accessors(chain = true)
public class Category extends BaseEntity<Category> {

    /**
     * 主键ID
     */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类编码
     */
    private String code;

    /**
     * 父级ID，0表示顶级分类
     */
    private Long parentId;

    /**
     * 层级
     */
    private Integer level;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 图标
     */
    private String icon;

    /**
     * 描述
     */
    private String description;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}