package org.clean.system.tenant.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.tenant.dto.TenantModifyDTO;
import org.clean.system.tenant.dto.TenantSaveDTO;
import org.clean.system.tenant.entity.SysTenant;
import org.clean.system.tenant.query.TenantPageQuery;
import org.clean.system.tenant.vo.TenantInfoVO;

import java.io.Serializable;

public interface SysTenantService {

    Page<SysTenant> pageTenant(Page<SysTenant> tenantPage, TenantPageQuery tenantPageQuery);

    void saveTenant(TenantSaveDTO tenantSaveDTO);

    void updateTenant(TenantModifyDTO tenantModifyDTO);

    void deleteTenant(Serializable serializableId);
    
    /**
     * 根据租户编码查询租户
     * @param tenantCode 租户编码
     * @return 租户信息
     */
    SysTenant getByCode(String tenantCode);

    /**
     * 根据租户编码查询可公开的租户信息
     * @param tenantCode 租户编码
     * @return 公开租户信息，不存在返回 null
     */
    TenantInfoVO getTenantInfo(String tenantCode);
    
    /**
     * 根据 ID 查询租户
     * @param id 租户ID
     * @return 租户信息
     */
    SysTenant getById(Long id);
    
    /**
     * 检查租户编码是否存在
     * @param tenantCode 租户编码
     * @param excludeId 排除的ID（用于更新时排除自身）
     * @return 是否存在
     */
    boolean checkCodeExists(String tenantCode, Long excludeId);
}
