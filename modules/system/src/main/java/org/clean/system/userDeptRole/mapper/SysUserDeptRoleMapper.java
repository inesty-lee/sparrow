package org.clean.system.userDeptRole.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;

import java.util.Collections;
import java.util.List;

@Mapper
public interface SysUserDeptRoleMapper extends BaseMapper<SysUserDeptRole> {

    default List<Long> listRoleIdsByUserAndDept(Long userId, Long deptId) {
        if (userId == null || deptId == null) {
            return Collections.emptyList();
        }
        return SysUserDeptRole.create()
                .select(SysUserDeptRole::getRoleId)
                .where(SysUserDeptRole::getUserId).eq(userId)
                .and(SysUserDeptRole::getDeptId).eq(deptId)
                .list()
                .stream()
                .map(SysUserDeptRole::getRoleId)
                .distinct()
                .toList();
    }
}
