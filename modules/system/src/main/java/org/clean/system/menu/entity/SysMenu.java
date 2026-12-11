package org.clean.system.menu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;

@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Accessors(chain = true)
@Table("sys_menu")
public class SysMenu extends BaseEntityWithoutTenant<SysMenu> {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long parentId;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 接口路径，如新增接口：/menu/add
     */
    private String api;
    /**
     * 菜单权限标识
     */
    private String permission;

    private String icon;
    /**
     * 菜单类型 （menu菜单 button按钮）
     */
    private String type;
    private String path;
    private String redirect;
    private String component;
    private boolean hidden;
    private boolean hiddenBreadcrumb;
    private boolean fullPage;

    private String tag;
    private Integer weight;
}
