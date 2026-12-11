package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号菜单保存DTO")
public class WeChatMenuSaveDTO {

    private Long id;
    private Long accountId;
    private Long parentId;
    private String name;
    private String menuType;
    private String menuKey;
    private String url;
    private String appId;
    private String pagePath;
    private String mediaId;
    private String articleId;
    private Integer sort;
    private Integer status;
}
