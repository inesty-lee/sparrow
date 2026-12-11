package org.clean.system.auth.service;

import org.clean.common.exception.BusinessException;
import org.clean.system.sms.service.SmsSendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 短信验证码服务单元测试：频率限制 / 每日上限 / 一次性校验
 */
@ExtendWith(MockitoExtension.class)
class SmsCodeServiceTest {

    private static final String PHONE = "13800000001";

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @Mock
    private SmsSendService smsSendService;

    private SmsCodeService service;

    @BeforeEach
    void setUp() {
        service = new SmsCodeService(stringRedisTemplate, smsSendService);
    }

    @Test
    @DisplayName("手机号格式非法时拒绝发送")
    void sendCodeRejectsInvalidPhone() {
        assertThrows(BusinessException.class, () -> service.sendCode("123"));
        assertThrows(BusinessException.class, () -> service.sendCode(null));
        verify(smsSendService, never()).send(anyString(), anyString(), anyMap());
    }

    @Test
    @DisplayName("正常发送：存储 6 位验证码并调用短信通道")
    void sendCodeStoresAndSends() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
        when(valueOps.increment(anyString())).thenReturn(1L);

        service.sendCode(PHONE);

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOps).set(startsWith("sms:code:"), codeCaptor.capture(), any(Duration.class));
        assertTrue(codeCaptor.getValue().matches("\\d{6}"));
        ArgumentCaptor<Map<String, String>> paramCaptor = ArgumentCaptor.forClass(Map.class);
        verify(smsSendService).send(eq("LOGIN_CODE"), eq(PHONE), paramCaptor.capture());
        assertEquals(codeCaptor.getValue(), paramCaptor.getValue().get("code"));
    }

    @Test
    @DisplayName("60 秒重发间隔内拒绝")
    void sendCodeRejectsWhenTooFrequent() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);

        BusinessException e = assertThrows(BusinessException.class, () -> service.sendCode(PHONE));
        assertTrue(e.getMessage().contains("频繁"));
        verify(smsSendService, never()).send(anyString(), anyString(), anyMap());
    }

    @Test
    @DisplayName("超过每日上限拒绝")
    void sendCodeRejectsDailyLimit() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
        when(valueOps.increment(anyString())).thenReturn(11L);

        BusinessException e = assertThrows(BusinessException.class, () -> service.sendCode(PHONE));
        assertTrue(e.getMessage().contains("上限"));
    }

    @Test
    @DisplayName("校验：验证码过期或不存在时拒绝")
    void verifyCodeRejectsExpired() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(anyString())).thenReturn(null);

        BusinessException e = assertThrows(BusinessException.class, () -> service.verifyCode(PHONE, "123456"));
        assertTrue(e.getMessage().contains("过期"));
    }

    @Test
    @DisplayName("校验：验证码错误拒绝")
    void verifyCodeRejectsWrongCode() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(anyString())).thenReturn("123456");

        BusinessException e = assertThrows(BusinessException.class, () -> service.verifyCode(PHONE, "654321"));
        assertTrue(e.getMessage().contains("错误"));
        // 一次性：无论对错都删除
        verify(stringRedisTemplate).delete(startsWith("sms:code:"));
    }

    @Test
    @DisplayName("校验：验证码正确通过并立即失效")
    void verifyCodeAcceptsAndConsumes() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(anyString())).thenReturn("123456");

        assertDoesNotThrow(() -> service.verifyCode(PHONE, "123456"));
        verify(stringRedisTemplate).delete(startsWith("sms:code:"));
    }
}
