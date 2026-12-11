package org.clean.common.secure;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 多认证域管理器。
 * <p>管理端沿用默认 StpUtil（Authorization），商家端/消费者端使用独立 StpLogic 与独立 token 头，
 * 避免同一账号在多个前端之间共享 token 和 Session。
 */
public final class AuthRealmManager {

    private static final Map<AuthRealm, StpLogic> LOGICS = new ConcurrentHashMap<>();

    /** 商家端 token 有效期：7 天 */
    private static final long B_REALM_TIMEOUT = 7 * 24 * 60 * 60L;

    /** 消费者端 token 有效期：30 天 */
    private static final long C_REALM_TIMEOUT = 30 * 24 * 60 * 60L;

    private AuthRealmManager() {
    }

    public static StpLogic logic(AuthRealm realm) {
        if (realm == null || realm == AuthRealm.ADMIN) {
            return StpUtil.stpLogic;
        }
        if (realm == AuthRealm.OPEN) {
            throw new IllegalArgumentException("公开接口不使用登录域");
        }
        return LOGICS.computeIfAbsent(realm, AuthRealmManager::buildLogic);
    }

    private static StpLogic buildLogic(AuthRealm realm) {
        SaTokenConfig global = SaManager.getConfig();
        if (global == null) {
            global = new SaTokenConfig();
        }
        SaTokenConfig config = new SaTokenConfig()
                .setTokenName(realm.getTokenName())
                .setTimeout(realmTimeout(realm, global))
                .setActiveTimeout(global.getActiveTimeout())
                // 商家端/消费者端按访问续签，避免日常使用中被迫重新登录
                .setAutoRenew(true)
                .setIsConcurrent(true)
                // 同一账号在不同客户端各自持有 token，不共享登录态
                .setIsShare(false)
                .setTokenStyle(global.getTokenStyle())
                .setTokenPrefix(global.getTokenPrefix())
                .setIsReadHeader(true)
                .setIsReadCookie(false)
                .setIsReadBody(false)
                .setIsWriteHeader(false)
                .setIsPrint(false);
        return new StpLogic(realm.getLoginType()).setConfig(config);
    }

    /**
     * 各认证域的 token 有效期。
     * <p>管理端沿用全局配置（24 小时绝对过期）；商家端 7 天、消费者端 30 天。
     */
    private static long realmTimeout(AuthRealm realm, SaTokenConfig global) {
        return switch (realm) {
            case B -> B_REALM_TIMEOUT;
            case C -> C_REALM_TIMEOUT;
            default -> global.getTimeout();
        };
    }

    /**
     * 当前请求命中的认证域：优先按 API 前缀判断，其次按 token 头判断，默认管理端。
     */
    public static AuthRealm currentRealm() {
        try {
            SaRequest request = SaHolder.getRequest();
            if (request == null) {
                return AuthRealm.ADMIN;
            }
            String path = request.getRequestPath();
            if (path != null) {
                if (path.startsWith("/api/c/")) {
                    return AuthRealm.C;
                }
                if (path.startsWith("/api/b/")) {
                    return AuthRealm.B;
                }
                if (path.startsWith("/api/open/")) {
                    return AuthRealm.OPEN;
                }
            }
            if (hasText(request.getHeader(AuthRealm.C.getTokenName()))) {
                return AuthRealm.C;
            }
            if (hasText(request.getHeader(AuthRealm.B.getTokenName()))) {
                return AuthRealm.B;
            }
        } catch (Exception ignored) {
            // 非 Web 线程（定时任务等）按管理端处理
        }
        return AuthRealm.ADMIN;
    }

    public static StpLogic currentLogic() {
        return logic(currentRealm());
    }

    public static String tokenName(AuthRealm realm) {
        return logic(realm).getConfigOrGlobal().getTokenName();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
