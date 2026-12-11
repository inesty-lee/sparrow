package org.clean.system.account.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.PasswordPolicy;
import org.clean.common.secure.SessionUser;
import org.clean.system.account.vo.AccountVO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final SysUserMapper sysUserMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public AccountVO getCurrentUserInfo() {
        SessionUser sessionUser = getSessionUser();
        SysUser user = sysUserMapper.selectOneById(sessionUser.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        AccountVO vo = new AccountVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modifyPassword(String oldPassword, String newPassword) {
        SessionUser sessionUser = getSessionUser();
        SysUser user = sysUserMapper.selectOneById(sessionUser.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 验证原密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        PasswordPolicy.validate(newPassword);
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.update(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAvatar(String fileName) {
        SessionUser sessionUser = getSessionUser();
        SysUser updateUser = sysUserMapper.selectOneById(sessionUser.getUserId());
        if (updateUser == null) {
            throw new BusinessException("用户不存在");
        }
        updateUser.setAvatar(fileName);
        sysUserMapper.update(updateUser);
    }

    private SessionUser getSessionUser() {
        SessionUser sessionUser = AuthContextHolder.getUser();
        if (sessionUser == null) {
            throw new BusinessException("用户未登录");
        }
        return sessionUser;
    }
}
