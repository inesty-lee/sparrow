package org.clean.system.auth.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.annotation.RateLimit;
import org.clean.common.annotation.RepeatSubmit;
import org.clean.common.core.R;
import org.clean.common.log.LoginLogHelper;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.service.CaptchaService;
import org.clean.system.auth.service.SmsCodeService;
import org.clean.system.auth.service.AuthService;
import org.clean.system.auth.vo.CaptchaVO;
import org.clean.system.auth.vo.TokenVO;
import org.clean.system.auth.vo.UserContextVO;
import org.clean.system.sse.SsePushService;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("auth")
@Tag(name = "登录管理")
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;
    private final SmsCodeService smsCodeService;
    private final SsePushService ssePushService;

    @GetMapping("captcha")
    @SaIgnore
    @Operation(summary = "获取登录图形验证码")
    @RateLimit(limit = 30, period = 60)
    public R<CaptchaVO> captcha() {
        return R.ok(captchaService.create());
    }

    @PostMapping("sms-code")
    @SaIgnore
    @Operation(summary = "发送短信登录验证码（需先通过图形验证码）")
    @RateLimit(limit = 10, period = 3600, message = "发送过于频繁，请稍后再试")
    @RepeatSubmit(interval = 3)
    public R<?> sendSmsCode(@RequestBody SmsCodeReq smsCodeReq) {
        // 防短信轰炸：先校验图形验证码
        captchaService.verify(smsCodeReq.getCaptchaId(), smsCodeReq.getCaptchaCode());
        smsCodeService.sendCode(smsCodeReq.getPhone());
        return R.ok("验证码已发送");
    }

    @PostMapping("login")
    @SaIgnore
    @Operation(summary = "登录")
    @RateLimit(limit = 10, period = 60, message = "登录尝试过于频繁，请稍后再试")
    @RepeatSubmit(interval = 2)
    public R<TokenVO> login(@RequestBody LoginReq loginReq) {
        UserLoginDTO loginDTO = loginReq.getLoginDTO();
        TokenVO tokenVO = authService.login(loginDTO);
        return R.ok(tokenVO);
    }

    @DeleteMapping("logout")
    @SaIgnore
    @Operation(summary = "注销")
    public R<?> logout() {
        long startTime = System.currentTimeMillis();
        try {
            // 获取当前用户信息用于记录日志
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                // 主动关闭 SSE 推送连接（前端会断开，此处为服务端兜底）
                ssePushService.closeUser(user.getUserId());
                // 记录登出日志
                LoginLogHelper.recordLogout(user.getUserId(), user.getUsername(),
                        System.currentTimeMillis() - startTime);
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，无法记录登出日志", e);
        }
        AuthContextHolder.logout();
        return R.ok("退出成功");
    }

    @GetMapping("user-info")
    @Operation(summary = "获取用户上下文信息")
    public R<UserContextVO> userInfo() {
        UserContextVO userContext = authService.getUserContext();
        return R.ok(userContext);
    }

}
