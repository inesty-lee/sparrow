package org.clean.system.auth.loginProvider;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.LoginType;
import org.clean.common.utils.AESUtil;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.dto.UsernamePasswordLoginDTO;
import org.clean.system.auth.service.LoginAttemptService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 账号密码登录提供者
 * 平台统一账号：用户名全局唯一，租户访问权限由父类校验
 */
@Component
@RequiredArgsConstructor
public class UsernameLoginProvider extends AbstractLoginProvider {

    private final SysUserMapper sysUserMapper;
    private final LoginAttemptService loginAttemptService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    protected void preAuthenticationCheck(UserLoginDTO loginDTO) {
        UsernamePasswordLoginDTO dto = (UsernamePasswordLoginDTO) loginDTO;
        if (StringUtils.isEmpty(dto.getUsername()) || StringUtils.isEmpty(dto.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
    }

    @Override
    protected SysUser authenticate(UserLoginDTO loginDTO) {
        UsernamePasswordLoginDTO dto = (UsernamePasswordLoginDTO) loginDTO;
        return doAuthenticate(dto);
    }

    /**
     * 平台统一账号：按用户名全局查询，租户访问权限由 AbstractLoginProvider 统一校验。
     */
    private SysUser doAuthenticate(UsernamePasswordLoginDTO dto) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysUser::getUsername, dto.getUsername());

        SysUser user = sysUserMapper.selectOneByQuery(query);
        if (null == user) {
            throw new BusinessException("账号或者密码错误");
        }
        // 锁定中直接拒绝，避免继续尝试
        loginAttemptService.assertNotLocked(user);
        // 验证密码，失败累计次数，达到阈值自动锁定
        try {
            validatePassword(dto.getPassword(), user.getPassword());
        } catch (BusinessException e) {
            loginAttemptService.recordFailure(user);
            throw e;
        }
        // 登录成功清零失败次数与锁定状态
        loginAttemptService.recordSuccess(user);
        // 验证状态
        validateState(user);

        return user;
    }

    /**
     * 验证用户状态（是否禁用）
     */
    private void validateState(SysUser user) {
        if (user.getState() == SysUserStateEnum.DISABLE) {
            throw new BusinessException("账号已禁用");
        }
    }

    /**
     * 验证密码
     */
    private void validatePassword(String inputPassword, String storedPassword) {
        if (storedPassword == null) {
            throw new BusinessException("账号或密码错误");
        }
        boolean passwordMatches = false;
        
        String decryptedPassword = inputPassword;
        try {
            decryptedPassword = AESUtil.decrypt(inputPassword);
        } catch (Exception e) {
            // 如果解密失败，说明可能是明文密码，直接使用原始值
        }
        
        // 支持 BCrypt 加密密码
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            passwordMatches = passwordEncoder.matches(decryptedPassword, storedPassword);
        } else {
            // 明文密码（向下兼容）
            passwordMatches = storedPassword.equals(decryptedPassword);
        }
        
        if (!passwordMatches) {
            throw new BusinessException("账号或密码错误");
        }
    }

    @Override
    protected String getLoginUsername(UserLoginDTO loginDTO) {
        if (loginDTO instanceof UsernamePasswordLoginDTO) {
            return ((UsernamePasswordLoginDTO) loginDTO).getUsername();
        }
        return "unknown";
    }

    @Override
    public boolean supports(LoginType loginType) {
        return loginType != null && loginType.equals(LoginType.USERNAME_PASSWORD);
    }
}