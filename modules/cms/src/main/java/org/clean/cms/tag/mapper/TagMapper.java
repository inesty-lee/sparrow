package org.clean.cms.tag.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.cms.tag.entity.Tag;

/**
 * 文章标签Mapper接口
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}