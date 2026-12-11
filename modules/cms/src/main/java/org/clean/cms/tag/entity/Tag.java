package org.clean.cms.tag.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.common.core.BaseEntity;

/**
 * 文章标签实体类
 */
@Data(staticConstructor = "create")
@EqualsAndHashCode(callSuper = true)
@Table(value = "cms_tag")
@Accessors(chain = true)
public class Tag extends BaseEntity<Tag> {

    /**
     * 主键ID
     */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /**
     * 标签名称
     */
    private String name;

    /**
     * 标签编码
     */
    private String code;

    /**
     * 标签颜色
     */
    private String color;

    /**
     * 描述
     */
    private String description;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}