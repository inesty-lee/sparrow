package org.clean.system.auth.wechat;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.service.WeChatAccountService;
import org.clean.system.wechat.service.WeChatClientFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 微信登录凭证校验：由服务端使用 code 换取 openId/unionId，
 * 前端传入的 unionId/openId 一律不可信。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatAuthService {

    private final WeChatProperties properties;
    private final WeChatAccountService accountService;
    private final WeChatClientFactory clientFactory;

    public WeChatSession code2Session(String appType, String code) {
        return code2Session(appType, null, code);
    }

    public WeChatSession code2Session(String appType, String appId, String code) {
        if (!StringUtils.hasText(code)) {
            throw new BusinessException("微信登录code不能为空");
        }
        String type = StringUtils.hasText(appType) ? appType.toUpperCase() : "MINI_PROGRAM";
        // 优先使用管理后台配置的公众号账号，未配置时回退到环境变量配置
        SysWechatAccount account = StringUtils.hasText(appId)
                ? accountService.findByAppId(appId)
                : accountService.findByAppType(type);
        String finalAppId;
        String appSecret;
        if (account != null) {
            finalAppId = account.getAppId();
            appSecret = account.getAppSecret();
        } else if (StringUtils.hasText(appId)) {
            throw new BusinessException("微信应用未配置: " + appId);
        } else {
            WeChatProperties.App app = properties.getApp(type);
            if (app == null) {
                throw new BusinessException("微信应用未配置: " + type);
            }
            finalAppId = app.getAppId();
            appSecret = app.getAppSecret();
        }
        if (!StringUtils.hasText(finalAppId) || !StringUtils.hasText(appSecret)) {
            throw new BusinessException("微信应用未配置: " + type);
        }

        try {
            if ("MINI_PROGRAM".equals(type)) {
                WxMaService maService = clientFactory.createMaService(finalAppId, appSecret);
                WxMaJscode2SessionResult session = maService.getUserService().getSessionInfo(code);
                return new WeChatSession(finalAppId, session.getOpenid(), session.getUnionid());
            }
            WxMpService mpService = clientFactory.createMpService(finalAppId, appSecret, null, null);
            WxOAuth2AccessToken accessToken = mpService.getOAuth2Service().getAccessToken(code);
            return new WeChatSession(finalAppId, accessToken.getOpenId(), accessToken.getUnionId());
        } catch (WxErrorException e) {
            String message = e.getError() == null ? e.getMessage() : e.getError().getErrorMsg();
            log.warn("微信登录失败, appType={}, errcode={}, errmsg={}", type,
                    e.getError() == null ? null : e.getError().getErrorCode(), message);
            throw new BusinessException("微信登录失败: " + message);
        }
    }

    public record WeChatSession(String appId, String openId, String unionId) {
    }
}
