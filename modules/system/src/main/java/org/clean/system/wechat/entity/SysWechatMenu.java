package org.clean.system.wechat.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_wechat_menu")
public class SysWechatMenu extends BaseEntityWithoutTenant<SysWechatMenu> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    private Long accountId;
    private Long parentId;
    private String name;
    /** container/click/view/miniprogram/media_id/article_id */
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
