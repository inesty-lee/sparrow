package org.clean.system.tenant.extension;

/**
 * 租户创建后的扩展初始化钩子
 * 由业务模块实现，通过 ObjectProvider 在创建租户默认数据后调用
 */
public interface TenantInitExtension {

    /**
     * 租户初始化回调
     *
     * @param tenantId   租户ID
     * @param tenantName 租户名称
     * @param rootDeptId 根部门ID（公司节点，业务表可用作公司ID）
     */
    void onTenantInitialized(Long tenantId, String tenantName, Long rootDeptId);
}
