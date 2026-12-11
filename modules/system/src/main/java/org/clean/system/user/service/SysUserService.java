package org.clean.system.user.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.user.dto.InviteUserDTO;
import org.clean.system.user.dto.UserModifyDTO;
import org.clean.system.user.dto.UserSaveDTO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.query.UserPageQuery;
import org.clean.system.user.vo.UserVO;

public interface SysUserService {

    /**
     * 分页查询用户
     */
    Page<UserVO> pageUser(Page<SysUser> userPage, UserPageQuery userPageQuery);

    /**
     * 获取用户详情
     */
    UserVO getUserById(Long id);

    /**
     * 添加用户
     */
    void saveUser(UserSaveDTO userSaveDTO);

    /**
     * 更新用户
     */
    void updateUser(UserModifyDTO userModifyDTO);

    /**
     * 删除用户
     */
    void deleteUser(Long id);
    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 修改密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 启用/禁用用户
     */
    void updateState(Long id, Integer state);

    /**
     * 邀请已有平台账号加入当前商家
     */
    void inviteUser(InviteUserDTO inviteUserDTO);

    /**
     * 解除账号登录锁定
     */
    void unlockUser(Long id);

    /**校验用户名是否存在
     */
    boolean checkUsernameExists(String username, Long excludeId);

    /**
     * 校验手机号是否存在
     */
    boolean checkPhoneExists(String phone, Long excludeId);

    /**
     * 校验邮箱是否存在
     */
    boolean checkEmailExists(String email, Long excludeId);

    // 部门切换相关方法已迁移至 UserDeptSwitchService
}
