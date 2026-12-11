package org.clean.system.auth.controller;

import org.clean.common.secure.LoginType;
import org.clean.system.auth.dto.PhoneCodeLoginDTO;
import org.clean.system.auth.dto.UsernamePasswordLoginDTO;
import org.clean.system.auth.dto.UserLoginDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 登录请求参数映射测试
 */
class LoginReqTest {

    @Test
    @DisplayName("账号密码登录：映射用户名密码/验证码/租户编码")
    void mapsUsernamePasswordLogin() {
        LoginReq req = new LoginReq();
        req.setLoginType(LoginType.USERNAME_PASSWORD);
        req.setUsername("admin");
        req.setPassword("123456");
        req.setCaptchaId("cid");
        req.setCaptchaCode("ab12");
        req.setTenantCode("DEFAULT");

        UserLoginDTO dto = req.getLoginDTO();
        UsernamePasswordLoginDTO passwordDto = assertInstanceOf(UsernamePasswordLoginDTO.class, dto);
        assertEquals("admin", passwordDto.getUsername());
        assertEquals("123456", passwordDto.getPassword());
        assertEquals("cid", passwordDto.getCaptchaId());
        assertEquals("ab12", passwordDto.getCaptchaCode());
        assertEquals("DEFAULT", dto.getTenantCode());
    }

    @Test
    @DisplayName("手机号登录：映射手机号与短信验证码")
    void mapsPhoneSmsLogin() {
        LoginReq req = new LoginReq();
        req.setLoginType(LoginType.PHONE_SMS);
        req.setPhone("13800000001");
        req.setSmsCode("654321");

        UserLoginDTO dto = req.getLoginDTO();
        PhoneCodeLoginDTO phoneDto = assertInstanceOf(PhoneCodeLoginDTO.class, dto);
        assertEquals("13800000001", phoneDto.getPhone());
        assertEquals("654321", phoneDto.getSmsCode());
    }

    @Test
    @DisplayName("缺少登录类型时抛出参数异常")
    void rejectsMissingLoginType() {
        LoginReq req = new LoginReq();
        assertThrows(IllegalArgumentException.class, req::getLoginDTO);
    }
}
