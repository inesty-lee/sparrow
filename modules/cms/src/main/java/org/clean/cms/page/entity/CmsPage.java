package org.clean.cms.page.entity;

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
@Table(value = "cms_page")
public class CmsPage extends Model<CmsPage> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String title;

    private String slug;

    private String content;

    private Integer status;

    private Integer sortOrder;

    private String seoTitle;

    private String seoKeywords;

    private String seoDescription;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
