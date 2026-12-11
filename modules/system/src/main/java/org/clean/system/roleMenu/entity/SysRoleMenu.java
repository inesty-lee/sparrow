package org.clean.system.roleMenu.entity;

import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.system.role.enums.DataScopeEnum;

import java.io.Serial;

@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Accessors(chain = true)
@Table("sys_role_menu")
public class SysRoleMenu extends Model<SysRoleMenu> {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 菜单ID
     */
    private Long menuId;

    /**
     * 该角色拥有该菜单时的数据范围；为空则沿用角色的全局数据范围
     */
    @Schema(description = "角色-菜单数据范围：1全部 2本部门 3本部门及下级 4仅本人；空则沿用角色全局范围")
    private DataScopeEnum dataScope;

}
