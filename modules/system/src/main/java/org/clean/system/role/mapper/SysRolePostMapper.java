package org.clean.system.role.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.system.role.entity.SysRolePost;

/**
 * 角色-岗位关联 Mapper
 */
@Mapper
public interface SysRolePostMapper extends BaseMapper<SysRolePost> {
}
