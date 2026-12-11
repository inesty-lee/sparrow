package org.clean.system.wechat.service;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.vo.WeChatJsSdkConfigVO;
import org.clean.system.wechat.vo.WeChatOAuthUserVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class WeChatJsSdkService {

    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public WeChatJsSdkConfigVO getConfig(Long accountId, String url) {
        if (!StringUtils.hasText(url)) {
            throw new BusinessException("url不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        WxJsapiSignature signature = apiClient.createJsapiSignature(account, url);
        WeChatJsSdkConfigVO vo = new WeChatJsSdkConfigVO();
        vo.setAppId(account.getAppId());
        vo.setTimestamp(String.valueOf(signature.getTimestamp()));
        vo.setNonceStr(signature.getNonceStr());
        vo.setSignature(signature.getSignature());
        vo.setUrl(url);
        return vo;
    }

    public String buildOAuthUrl(Long accountId, String redirectUri, String scope) {
        if (!StringUtils.hasText(redirectUri)) {
            throw new BusinessException("redirectUri不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        String finalScope = StringUtils.hasText(scope) ? scope : "snsapi_userinfo";
        return apiClient.buildOAuthUrl(account, redirectUri, finalScope);
    }

    public WeChatOAuthUserVO getOAuthUser(Long accountId, String code) {
        if (!StringUtils.hasText(code)) {
            throw new BusinessException("code不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        WxOAuth2AccessToken accessToken = apiClient.oauthAccessToken(account, code);
        WxOAuth2UserInfo user = apiClient.oauthUserInfo(account, accessToken);
        WeChatOAuthUserVO vo = new WeChatOAuthUserVO();
        vo.setOpenId(user.getOpenid());
        vo.setUnionId(StringUtils.hasText(user.getUnionId()) ? user.getUnionId() : accessToken.getUnionId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getHeadImgUrl());
        vo.setSex(user.getSex());
        vo.setCity(user.getCity());
        vo.setProvince(user.getProvince());
        vo.setCountry(user.getCountry());
        vo.setPrivilege(user.getPrivileges() == null ? null : Arrays.asList(user.getPrivileges()));
        return vo;
    }
}
