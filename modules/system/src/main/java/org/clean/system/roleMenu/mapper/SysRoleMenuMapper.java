package org.clean.system.roleMenu.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    default List<Long> listMenuIdsByRoleIds(List<Long> roleIdList) {
        if (CollectionUtils.isEmpty(roleIdList)) {
            return Collections.emptyList();
        }
        return SysRoleMenu.create()
                .select(SysRoleMenu::getMenuId)
                .where(SysRoleMenu::getRoleId).in(roleIdList)
                .list()
                .stream()
                .map(SysRoleMenu::getMenuId).toList();
    }

}
