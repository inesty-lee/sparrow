package org.clean.common.secure;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Session 级别的用户身份信息（轻量级）
 * 职责：只保存在 Sa-Token Session 中，用于快速获取当前登录用户的基础身份
 * 注意：不包含权限、角色、菜单等复杂数据，这些由 UserContextVO 在需要时查询
 */
@Data
public class SessionUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 真实姓名（用于操作日志记录）
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 账号类型: PLATFORM/B/C
     */
    private String userCategory;

    /**
     * 登录客户端类型: admin/mobile/portal/mini-app
     */
    private String clientType;

    /**
     * 客户端唯一标识，对应 sys_client.client_id
     */
    private String clientId;

    /**
     * 认证域: admin/b/c
     */
    private String realm;
    
    /**
     * 这里存的是登录部门的ID，一个用户有可能属于多个部门，但是业务数据入库的时候只可能属于某一个部门
     */
    private Long deptId;


    /**
     * 创建 SessionUser
     */
    public static SessionUser of(Long userId, Long tenantId, String username, String nickname, String realName,
                                 String phone, String email, String avatar, String userCategory) {
        SessionUser user = new SessionUser();
        user.setUserId(userId);
        user.setTenantId(tenantId);
        user.setUsername(username);
        user.setNickname(nickname);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAvatar(avatar);
        user.setUserCategory(userCategory);
        return user;
    }

}
