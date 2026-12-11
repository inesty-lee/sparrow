package org.clean.system.account.service;

import org.clean.system.account.vo.AccountVO;

/**
 * 个人账号服务：当前登录用户自身的账号信息维护
 */
public interface AccountService {

    /**
     * 获取当前登录用户账号信息
     */
    AccountVO getCurrentUserInfo();

    /**
     * 修改当前用户密码
     */
    void modifyPassword(String oldPassword, String newPassword);

    /**
     * 更新当前用户头像
     */
    void updateAvatar(String fileName);
}
