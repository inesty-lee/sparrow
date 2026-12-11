package org.clean.system.auth.service;

import org.clean.common.exception.BusinessException;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @InjectMocks
    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(loginAttemptService, "maxFailCount", 3);
        ReflectionTestUtils.setField(loginAttemptService, "lockMinutes", 15);
    }

    @Test
    void 未锁定时允许登录() {
        SysUser user = user(1L, 0, null);
        assertDoesNotThrow(() -> loginAttemptService.assertNotLocked(user));
    }

    @Test
    void 锁定未到期时拒绝登录() {
        SysUser user = user(1L, 3, LocalDateTime.now().plusMinutes(10));
        assertThrows(BusinessException.class, () -> loginAttemptService.assertNotLocked(user));
    }

    @Test
    void 锁定到期后允许登录() {
        SysUser user = user(1L, 3, LocalDateTime.now().minusMinutes(1));
        assertDoesNotThrow(() -> loginAttemptService.assertNotLocked(user));
    }

    @Test
    void 达到阈值时写入锁定时间() {
        SysUser user = user(8L, 2, null);

        loginAttemptService.recordFailure(user);

        ArgumentCaptor<LocalDateTime> lockCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(sysUserMapper).updateLoginFailure(eq(8L), eq(3), lockCaptor.capture());
        assertNotNull(lockCaptor.getValue());
        assertTrue(lockCaptor.getValue().isAfter(LocalDateTime.now()));
    }

    @Test
    void 未达阈值时只累计次数() {
        SysUser user = user(9L, 0, null);

        loginAttemptService.recordFailure(user);

        verify(sysUserMapper).updateLoginFailure(eq(9L), eq(1), isNull());
    }

    @Test
    void 登录成功清零失败状态() {
        SysUser user = user(10L, 2, LocalDateTime.now().plusMinutes(5));

        loginAttemptService.recordSuccess(user);

        verify(sysUserMapper).resetLoginLock(10L);
    }

    @Test
    void 无失败记录时不触发更新() {
        SysUser user = user(11L, 0, null);

        loginAttemptService.recordSuccess(user);

        verify(sysUserMapper, never()).resetLoginLock(any());
    }

    @Test
    void 管理员手动解锁() {
        loginAttemptService.unlock(12L);

        verify(sysUserMapper).resetLoginLock(12L);
    }

    private SysUser user(Long id, Integer failCount, LocalDateTime lockUntil) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setLoginFailCount(failCount);
        user.setLockUntil(lockUntil);
        return user;
    }
}
