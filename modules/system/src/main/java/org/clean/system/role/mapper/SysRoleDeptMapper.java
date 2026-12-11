package org.clean.system.role.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.system.role.entity.SysRoleDept;

/**
 * 角色-部门关联 Mapper
 */
@Mapper
public interface SysRoleDeptMapper extends BaseMapper<SysRoleDept> {
}
