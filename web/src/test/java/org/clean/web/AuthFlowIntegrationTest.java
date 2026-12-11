package org.clean.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.ClientType;
import org.clean.system.auth.dto.UsernamePasswordLoginDTO;
import org.clean.system.auth.service.AuthService;
import org.clean.system.auth.service.CaptchaService;
import org.clean.system.auth.vo.CaptchaVO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 认证与安全底座集成测试：登录、失败锁定、未登录拦截、traceId 透传。
 */
@AutoConfigureMockMvc
class AuthFlowIntegrationTest extends AbstractIntegrationTest {

    private static final String CAPTCHA_KEY_PREFIX = "captcha:";

    @Autowired
    private AuthService authService;
    @Autowired
    private CaptchaService captchaService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void 平台管理员账号密码登录成功() throws Exception {
        CaptchaVO captcha = captchaService.create();
        Map<String, Object> body = new HashMap<>();
        body.put("loginType", "USERNAME_PASSWORD");
        body.put("username", "admin");
        body.put("password", "123456");
        body.put("tenantCode", "DEFAULT");
        body.put("clientType", "admin");
        body.put("captchaId", captcha.getCaptchaId());
        body.put("captchaCode", captchaCode(captcha));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.realm").value("admin"));
    }

    @Test
    void 密码错误累计失败次数() {
        SysUser user = createPlatformUser("it_fail_user", "13800001001", "Passw0rd1");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(passwordLogin(user.getUsername(), "WrongPass1")));

        assertEquals("账号或者密码错误", ex.getMessage());
        assertEquals(1, sysUserMapper.selectOneById(user.getId()).getLoginFailCount());
    }

    @Test
    void 连续失败达到阈值后锁定账号() {
        SysUser user = createPlatformUser("it_lock_user", "13800001002", "Passw0rd1");

        for (int i = 0; i < 5; i++) {
            assertThrows(BusinessException.class,
                    () -> authService.login(passwordLogin(user.getUsername(), "WrongPass1")));
        }

        SysUser locked = sysUserMapper.selectOneById(user.getId());
        assertNotNull(locked.getLockUntil());
        assertTrue(locked.getLockUntil().isAfter(LocalDateTime.now()));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(passwordLogin(user.getUsername(), "Passw0rd1")));
        assertTrue(ex.getMessage().contains("账号已锁定"));
    }

    @Test
    void 未登录访问受保护接口返回401() throws Exception {
        mockMvc.perform(get("/user/page"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 响应透传traceId() throws Exception {
        mockMvc.perform(get("/user/page").header("X-Trace-Id", "it-trace-001"))
                .andExpect(header().string("X-Trace-Id", "it-trace-001"));
    }

    private UsernamePasswordLoginDTO passwordLogin(String username, String password) {
        CaptchaVO captcha = captchaService.create();
        UsernamePasswordLoginDTO dto = new UsernamePasswordLoginDTO(username, password);
        dto.setTenantCode("DEFAULT");
        dto.setClientType(ClientType.ADMIN);
        dto.setCaptchaId(captcha.getCaptchaId());
        dto.setCaptchaCode(captchaCode(captcha));
        return dto;
    }

    private String captchaCode(CaptchaVO captcha) {
        return stringRedisTemplate.opsForValue().get(CAPTCHA_KEY_PREFIX + captcha.getCaptchaId());
    }

    private SysUser createPlatformUser(String username, String phone, String rawPassword) {
        SysUser user = new SysUser();
        user.setTenantId(1L);
        user.setUsername(username + "_" + UUID.randomUUID().toString().substring(0, 6));
        user.setPhone(phone);
        user.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
        user.setUserCategory(UserCategoryEnum.PLATFORM);
        user.setState(SysUserStateEnum.ENABLE);
        sysUserMapper.insert(user);
        return user;
    }
}
