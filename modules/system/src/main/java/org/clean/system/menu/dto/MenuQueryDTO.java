package org.clean.system.menu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 菜单查询DTO
 */
@Data
@Schema(description = "菜单查询DTO")
public class MenuQueryDTO {

    @Schema(description = "菜单标题（模糊查询）")
    private String title;

    @Schema(description = "菜单类型：menu-菜单，button-按钮")
    private String type;

    @Schema(description = "父菜单ID")
    private Long parentId;

    @Schema(description = "是否隐藏")
    private Boolean hidden;

    @Schema(description = "路由路径（模糊查询）")
    private String path;

    @Schema(description = "权限标识（模糊查询）")
    private String permission;
}
