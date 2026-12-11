package org.clean.system.menu.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新菜单DTO
 */
@Data
@Schema(description = "更新菜单DTO")
@JsonIgnoreProperties(ignoreUnknown = true)  // ✅ 忽略未知字段
public class MenuUpdateDTO {

    @NotNull(message = "菜单ID不能为空")
    @Schema(description = "菜单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
    @Schema(description = "父菜单ID（0或null表示顶级菜单）")
    private Long parentId;
    @NotBlank(message = "菜单标题不能为空")
    @Schema(description = "菜单标题")
    private String name;
    private String permission;
    private String path;
    private String component;
    private MenuAddDTO.MenuMetaDTO meta;
    private String redirect;

    @Data
    public static class MenuMetaDTO {
        private String title;
        private String type;
        private String api;
        private String icon;
        private boolean fullPage;
        private boolean hidden;
        private boolean hiddenBreadcrumb;
        private String tag;
        private Integer weight;
    }

}
