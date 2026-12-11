package org.clean.system.role.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 数据权限授权DTO
 */
@Data
@Schema(description = "数据权限授权DTO")
public class GrantDataPermissionDTO {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "数据 ID列表（菜单ID/区域ID/部门ID/岗位ID）")
    private List<Long> dataIds;

    @Schema(description = "数据范围: 1-全部, 2-本部门, 3-本部门及下级, 4-仅本人, 5-自定义")
    private Integer dataScope;
}
