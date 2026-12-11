package org.clean.system.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 登录失败锁定：连续失败达到阈值后锁定账号一段时间，成功登录后清零。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private final SysUserMapper sysUserMapper;

    /**
     * 触发锁定的连续失败次数
     */
    @Value("${app.security.login.max-fail-count:5}")
    private int maxFailCount;

    /**
     * 锁定持续时间（分钟）
     */
    @Value("${app.security.login.lock-minutes:15}")
    private long lockMinutes;

    /**
     * 校验账号是否处于锁定期，锁定中直接拒绝登录。
     */
    public void assertNotLocked(SysUser user) {
        if (user == null || user.getLockUntil() == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (!user.getLockUntil().isAfter(now)) {
            return;
        }
        long remainingMinutes = Math.max(1, Duration.between(now, user.getLockUntil()).toMinutes() + 1);
        throw new BusinessException("账号已锁定，请在 " + remainingMinutes + " 分钟后重试");
    }

    /**
     * 记录一次登录失败；达到阈值时锁定账号。
     * <p>使用定向 SQL 更新，避免实体更新触发乐观锁校验。
     */
    public void recordFailure(SysUser user) {
        if (user == null || user.getId() == null) {
            return;
        }
        int failCount = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
        LocalDateTime lockUntil = failCount >= maxFailCount
                ? LocalDateTime.now().plusMinutes(lockMinutes) : null;
        if (lockUntil != null) {
            log.warn("账号连续登录失败达到阈值，已锁定: userId={}, failCount={}, lockUntil={}",
                    user.getId(), failCount, lockUntil);
        }
        sysUserMapper.updateLoginFailure(user.getId(), failCount, lockUntil);
    }

    /**
     * 登录成功或密码被重置时清零失败次数并解除锁定。
     */
    public void recordSuccess(SysUser user) {
        if (user == null || user.getId() == null) {
            return;
        }
        if ((user.getLoginFailCount() == null || user.getLoginFailCount() == 0) && user.getLockUntil() == null) {
            return;
        }
        clear(user.getId());
    }

    /**
     * 管理员手动解锁。
     */
    public void unlock(Long userId) {
        if (userId == null) {
            return;
        }
        clear(userId);
        log.info("账号已手动解锁: userId={}", userId);
    }

    private void clear(Long userId) {
        sysUserMapper.resetLoginLock(userId);
    }
}
