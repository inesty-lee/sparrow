package org.clean.system.role.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 角色-菜单数据范围保存DTO
 * 仅为已在 sys_role_menu 中授权的菜单更新 data_scope；未授权的菜单项将被忽略。
 */
@Data
@Schema(description = "角色-菜单数据范围保存DTO")
public class RoleMenuScopeDTO {

    @NotNull(message = "角色ID不能为空")
    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "菜单范围项列表（menuId 为空或 dataScope 为空表示沿用角色全局范围）")
    private List<MenuScopeItem> items;

    @Data
    public static class MenuScopeItem {
        @NotNull(message = "菜单ID不能为空")
        @Schema(description = "菜单ID")
        private Long menuId;

        @Schema(description = "数据范围code：1全部 2本部门 3本部门及下级 4仅本人；null 表示沿用角色全局范围")
        private Integer dataScope;
    }
}
