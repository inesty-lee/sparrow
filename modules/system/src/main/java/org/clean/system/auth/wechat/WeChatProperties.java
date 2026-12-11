package org.clean.system.auth.wechat;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信应用配置。支持同一开放平台下的多个应用：
 * MINI_PROGRAM / MP / APP。
 */
@Data
@Component
@ConfigurationProperties(prefix = "wechat")
public class WeChatProperties {

    private Map<String, App> apps = new HashMap<>();

    public App getApp(String appType) {
        if (appType == null) {
            return null;
        }
        App app = apps.get(appType.toUpperCase());
        if (app != null) {
            return app;
        }
        return apps.get(appType);
    }

    @Data
    public static class App {
        private String appId;
        private String appSecret;
    }
}
