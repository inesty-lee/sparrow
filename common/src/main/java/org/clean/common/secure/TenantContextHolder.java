package org.clean.common.secure;

import lombok.extern.slf4j.Slf4j;

/**
 * 租户上下文持有类
 * 基于 ThreadLocal 实现，用于在当前线程中存储租户信息

 * 使用场景：
 * 1. 请求进入时设置租户ID
 * 2. 业务代码中获取当前租户ID
 * 3. MyBatis拦截器中自动添加租户过滤条件
 */
@Slf4j
public class TenantContextHolder {

    /**
     * 租户ID持有者
     */
    private static final ThreadLocal<Long> TENANT_ID_HOLDER = new ThreadLocal<>();
    
    /**
     * 租户编码缓存（用于登录等场景）
     */
    private static final ThreadLocal<String> TENANT_CODE_HOLDER = new ThreadLocal<>();
    
    /**
     * 是否忽略租户过滤（超级管理员等场景）
     */
    private static final ThreadLocal<Boolean> IGNORE_TENANT = new ThreadLocal<>();
    
    /**
     * 默认租户ID（系统租户）
     */
    public static final Long DEFAULT_TENANT_ID = 1L;
    
    /**
     * 默认租户编码（系统租户）
     */
    public static final String DEFAULT_TENANT_CODE = "DEFAULT";

    /**
     * 设置当前租户ID
     */
    public static void setTenantId(Long tenantId) {
        if (tenantId != null) {
            TENANT_ID_HOLDER.set(tenantId);
            log.debug("Set tenant context: tenantId={}", tenantId);
        }
    }

    /**
     * 获取当前租户ID
     */
    public static Long getTenantId() {
        return TENANT_ID_HOLDER.get();
    }
    
    /**
     * 获取当前租户ID，如果为空则返回默认租户
     */
    public static Long getTenantIdOrDefault() {
        Long tenantId = TENANT_ID_HOLDER.get();
        return tenantId != null ? tenantId : DEFAULT_TENANT_ID;
    }

    /**
     * 获取当前登录租户ID（推荐用于业务取值）
     * 与 TenantIdFactory 一致的三级获取：ThreadLocal → 登录用户 Session → 默认租户。
     * 注意：TENANT_ID_HOLDER 仅在登录过程中临时设置、登录完成后即清除，
     * 正常请求中为 null，必须回退到登录用户的租户，否则会误判为默认租户。
     */
    public static Long getCurrentTenantId() {
        Long tenantId = getTenantId();
        if (tenantId == null) {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                tenantId = user.getTenantId();
            }
        }
        return tenantId != null ? tenantId : DEFAULT_TENANT_ID;
    }

    /**
     * 设置租户编码
     */
    public static void setTenantCode(String tenantCode) {
        if (tenantCode != null) {
            TENANT_CODE_HOLDER.set(tenantCode);
        }
    }

    /**
     * 获取租户编码
     */
    public static String getTenantCode() {
        return TENANT_CODE_HOLDER.get();
    }

    /**
     * 设置是否忽略租户过滤
     */
    public static void setIgnoreTenant(boolean ignore) {
        IGNORE_TENANT.set(ignore);
    }

    /**
     * 是否忽略租户过滤
     */
    public static boolean isIgnoreTenant() {
        Boolean ignore = IGNORE_TENANT.get();
        return ignore != null && ignore;
    }

    /**
     * 清除租户上下文
     * 注意：在请求结束时必须调用，防止内存泄漏
     */
    public static void clear() {
        TENANT_ID_HOLDER.remove();
        TENANT_CODE_HOLDER.remove();
        IGNORE_TENANT.remove();
        log.debug("Tenant context cleared");
    }

    /**
     * 在忽略租户过滤的上下文中执行操作
     * @param runnable 要执行的操作
     */
    public static void executeWithoutTenantFilter(Runnable runnable) {
        Boolean originalIgnore = IGNORE_TENANT.get();
        try {
            IGNORE_TENANT.set(true);
            runnable.run();
        } finally {
            if (originalIgnore != null) {
                IGNORE_TENANT.set(originalIgnore);
            } else {
                IGNORE_TENANT.remove();
            }
        }
    }

    /**
     * 在指定租户上下文中执行操作
     * @param tenantId 临时租户ID
     * @param runnable 要执行的操作
     */
    public static void executeWithTenant(Long tenantId, Runnable runnable) {
        Long originalTenantId = TENANT_ID_HOLDER.get();
        try {
            TENANT_ID_HOLDER.set(tenantId);
            runnable.run();
        } finally {
            if (originalTenantId != null) {
                TENANT_ID_HOLDER.set(originalTenantId);
            } else {
                TENANT_ID_HOLDER.remove();
            }
        }
    }
}
