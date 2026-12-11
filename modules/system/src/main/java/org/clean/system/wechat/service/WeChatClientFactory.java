package org.clean.system.wechat.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WxJava 客户端工厂，按公众号账号缓存 WxMpService / WxMaService。
 * access_token、jsapi_ticket 由 WxJava 的 ConfigStorage 自动管理。
 */
@Service
public class WeChatClientFactory {

    private final Map<Long, WxMpService> mpServices = new ConcurrentHashMap<>();
    private final Map<Long, WxMaService> maServices = new ConcurrentHashMap<>();

    public WxMpService getMpService(SysWechatAccount account) {
        return mpServices.computeIfAbsent(account.getId(), id -> createMpService(
                account.getAppId(), account.getAppSecret(), account.getToken(), account.getEncodingAesKey()));
    }

    public WxMaService getMaService(SysWechatAccount account) {
        return maServices.computeIfAbsent(account.getId(), id -> createMaService(
                account.getAppId(), account.getAppSecret()));
    }

    public WxMpService createMpService(String appId, String appSecret, String token, String aesKey) {
        WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
        config.setAppId(appId);
        config.setSecret(appSecret);
        if (StringUtils.hasText(token)) {
            config.setToken(token);
        }
        if (StringUtils.hasText(aesKey)) {
            config.setAesKey(aesKey);
        }
        WxMpServiceImpl service = new WxMpServiceImpl();
        service.setWxMpConfigStorage(config);
        service.setMaxRetryTimes(1);
        return service;
    }

    public WxMaService createMaService(String appId, String appSecret) {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        config.setAppid(appId);
        config.setSecret(appSecret);
        WxMaServiceImpl service = new WxMaServiceImpl();
        service.setWxMaConfig(config);
        return service;
    }

    /**
     * 账号配置变更或删除时清理缓存，避免继续使用旧的 AppSecret/Token。
     */
    public void evict(Long accountId) {
        mpServices.remove(accountId);
        maServices.remove(accountId);
    }
}
