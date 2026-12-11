package org.clean.cms.category.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.cms.category.entity.Category;

/**
 * 文章分类Mapper接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}