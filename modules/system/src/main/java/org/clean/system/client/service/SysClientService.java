package org.clean.system.client.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryCondition;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.system.client.entity.SysClient;
import org.clean.system.client.mapper.SysClientMapper;
import org.clean.system.tenant.entity.SysTenant;
import org.clean.system.tenant.enums.TenantStatusEnum;
import org.clean.system.tenant.service.SysTenantService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

import static com.mybatisflex.core.query.QueryMethods.column;

@Service
@RequiredArgsConstructor
public class SysClientService {

    private static final Set<String> PLATFORMS = Set.of("PC", "H5", "MP", "APP");
    private static final Set<String> REALMS = Set.of("admin", "b", "c", "open");
    private static final Set<String> TENANT_SCOPES = Set.of("PLATFORM", "TENANT");
    private static final String BUILT_IN_CLIENT = "admin-web";

    private final SysClientMapper clientMapper;
    private final SysTenantService tenantService;

    public Page<SysClient> page(Integer pageNumber, Integer pageSize, String keyword,
                                String realm, Integer status) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysClient::getRealm, realm, StringUtils.hasText(realm))
                .eq(SysClient::getStatus, status, status != null)
                .orderBy(SysClient::getCreateTime, false);
        if (StringUtils.hasText(keyword)) {
            QueryCondition condition = column("client_id").like(keyword)
                    .or(column("name").like(keyword));
            query.and(condition);
        }
        return clientMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }

    /**
     * 登录时按 clientId 查找启用中的客户端。
     */
    public SysClient getEnabledByClientId(String clientId) {
        if (!StringUtils.hasText(clientId)) {
            return null;
        }
        return clientMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysClient::getClientId, clientId.trim())
                .eq(SysClient::getStatus, 1));
    }

    public SysClient save(SysClient client) {
        normalize(client);
        checkClientIdUnique(client.getClientId(), null);
        if (client.getStatus() == null) {
            client.setStatus(1);
        }
        clientMapper.insert(client);
        return client;
    }

    public SysClient update(SysClient client) {
        if (client.getId() == null) {
            throw new BusinessException("客户端ID不能为空");
        }
        SysClient old = clientMapper.selectOneById(client.getId());
        if (old == null) {
            throw new BusinessException("客户端不存在");
        }
        normalize(client);
        if (BUILT_IN_CLIENT.equals(old.getClientId()) && !BUILT_IN_CLIENT.equals(client.getClientId())) {
            throw new BusinessException("内置管理端客户端不允许修改 clientId");
        }
        checkClientIdUnique(client.getClientId(), client.getId());
        client.setVersion(old.getVersion());
        clientMapper.update(client);
        return client;
    }

    public void delete(Long id) {
        SysClient client = clientMapper.selectOneById(id);
        if (client == null) {
            throw new BusinessException("客户端不存在");
        }
        if (BUILT_IN_CLIENT.equals(client.getClientId())) {
            throw new BusinessException("内置管理端客户端不允许删除");
        }
        clientMapper.deleteById(id);
    }

    private void normalize(SysClient client) {
        if (!StringUtils.hasText(client.getClientId()) || !StringUtils.hasText(client.getName())) {
            throw new BusinessException("clientId 和名称不能为空");
        }
        client.setClientId(client.getClientId().trim());
        if (!client.getClientId().matches("[A-Za-z0-9_-]{2,64}")) {
            throw new BusinessException("clientId 只能包含字母、数字、下划线和中划线，长度 2-64");
        }
        client.setPlatform(upper(client.getPlatform()));
        client.setRealm(lower(client.getRealm()));
        client.setTenantScope(upper(client.getTenantScope()));
        if (!PLATFORMS.contains(client.getPlatform())) {
            throw new BusinessException("不支持的平台类型: " + client.getPlatform());
        }
        if (!REALMS.contains(client.getRealm())) {
            throw new BusinessException("不支持的权限域: " + client.getRealm());
        }
        if (!StringUtils.hasText(client.getTenantScope())) {
            client.setTenantScope("TENANT");
        }
        if (!TENANT_SCOPES.contains(client.getTenantScope())) {
            throw new BusinessException("不支持的租户范围: " + client.getTenantScope());
        }
        if (client.getTokenTtl() != null && client.getTokenTtl() <= 0) {
            throw new BusinessException("Token 有效期必须大于 0");
        }
        // 商家端必须归属一个租户，登录时由客户端决定租户，避免前端随意切换
        client.setTenantCode(StringUtils.hasText(client.getTenantCode())
                ? client.getTenantCode().trim() : null);
        if ("b".equals(client.getRealm())) {
            if (!StringUtils.hasText(client.getTenantCode())) {
                throw new BusinessException("商家端客户端必须绑定租户编码");
            }
            SysTenant tenant = tenantService.getByCode(client.getTenantCode());
            if (tenant == null) {
                throw new BusinessException("租户不存在: " + client.getTenantCode());
            }
            if (tenant.getStatus() != TenantStatusEnum.ENABLE) {
                throw new BusinessException("租户已被禁用: " + client.getTenantCode());
            }
            client.setTenantScope("TENANT");
            client.setTenantCode(tenant.getTenantCode());
        }
    }

    private void checkClientIdUnique(String clientId, Long excludeId) {
        QueryWrapper query = QueryWrapper.create().eq(SysClient::getClientId, clientId);
        if (excludeId != null) {
            query.ne(SysClient::getId, excludeId);
        }
        if (clientMapper.selectCountByQuery(query) > 0) {
            throw new BusinessException("clientId 已存在: " + clientId);
        }
    }

    private String upper(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private String lower(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }
}
