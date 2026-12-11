package org.clean.system.menu.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 添加菜单DTO
 */
@Data
@Schema(description = "添加菜单DTO")
@JsonIgnoreProperties(ignoreUnknown = true)  // ✅ 忽略未知字段
public class MenuAddDTO {

    @Schema(description = "父菜单ID（0或null表示顶级菜单）")
    private Long parentId = 0L;
    @NotBlank(message = "菜单标题不能为空")
    @Schema(description = "菜单标题")
    private String name;
    private String path;
    private String permission;
    private String component;
    private MenuMetaDTO meta;

    private String redirect;


    @Data
    public static class MenuMetaDTO {
        private String title;
        private String api;
        private String type;
        private String icon;
        private boolean fullPage;
        private boolean hidden;
        private boolean hiddenBreadcrumb;
        private String tag;
        private Integer weight;
    }

}
