package org.clean.common.config;

import com.mybatisflex.core.tenant.TenantFactory;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.springframework.stereotype.Component;

/**
 * 多租户ID工厂
 * 用于MyBatis-Flex的多租户数据隔离
 * 
 * 从以下顺序获取租户ID：
 * 1. TenantContextHolder（登录时临时设置）
 * 2. SessionUser（已登录用户的Session）
 * 3. 默认租户ID
 */
@Component
@Slf4j
public class TenantIdFactory implements TenantFactory {

    @Override
    public Object[] getTenantIds() {
        // 检查是否忽略租户过滤
        if (TenantContextHolder.isIgnoreTenant()) {
            return null;
        }
        
        Long tenantId = null;
        
        // 1. 优先从 TenantContextHolder 获取（登录时使用）
        tenantId = TenantContextHolder.getTenantId();
        
        // 2. 从 SessionUser 获取（已登录用户）
        if (tenantId == null) {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                tenantId = user.getTenantId();
            }
        }
        
        // 3. 使用默认租户
        if (tenantId == null) {
            tenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        log.debug("Tenant filter applied: tenantId={}", tenantId);
        return new Object[]{tenantId};
    }
}
