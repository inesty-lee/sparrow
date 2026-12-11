package org.clean.system.auth.listener;

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import com.mybatisflex.core.update.UpdateChain;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.user.entity.SysUser;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Sa-Token 登录监听器
 * 用于在用户登录/登出时执行额外逻辑
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class LoginListener extends SaTokenListenerForSimple {

    // ✅ 直接使用 MyBatis-Flex 的 UpdateChain，不需要 Repository 层

    @Override
    public void doLogin(String loginType, Object loginId, String tokenValue, SaLoginParameter loginParameter) {
        // ✅ 直接使用 loginId，不要通过 AuthContextHolder.getUser()
        // 因为此时请求头中没有 token，getUser() 会失败
        UpdateChain.of(SysUser.class)
                .set(SysUser::getLastLoginTime, LocalDateTime.now())
                .where(SysUser::getId).eq(loginId)
                .update();
        log.info("用户登录: userId={}, token={}", loginId, tokenValue);
    }

    @Override
    public void doLogout(String loginType, Object loginId, String tokenValue) {
        log.info("用户注销: userId={}", loginId);
    }

}
