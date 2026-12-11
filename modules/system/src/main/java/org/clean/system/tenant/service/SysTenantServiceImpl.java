package org.clean.system.tenant.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.BeanExUtils;
import org.clean.common.utils.ExceptionUtil;
import org.clean.common.utils.TenantCodeGenerator;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.enums.DeptStatusEnum;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.menu.entity.SysMenu;
import org.clean.system.menu.mapper.SysMenuMapper;
import org.clean.system.role.entity.SysRole;
import org.clean.system.role.enums.DataScopeEnum;
import org.clean.system.role.mapper.SysRoleMapper;
import org.clean.system.roleMenu.entity.SysRoleMenu;
import org.clean.system.roleMenu.mapper.SysRoleMenuMapper;
import org.clean.system.tenant.dto.TenantModifyDTO;
import org.clean.system.tenant.dto.TenantSaveDTO;
import org.clean.system.tenant.entity.SysTenant;
import org.clean.system.tenant.enums.TenantStatusEnum;
import org.clean.system.tenant.extension.TenantInitExtension;
import org.clean.system.tenant.mapper.SysTenantMapper;
import org.clean.system.tenant.query.TenantPageQuery;
import org.clean.system.tenant.vo.TenantInfoVO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.entity.BUserMembership;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.mapper.BUserMembershipMapper;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;
import org.clean.system.userDeptRole.mapper.SysUserDeptRoleMapper;
import org.clean.system.userRole.entity.SysUserRole;
import org.clean.system.userRole.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysTenantServiceImpl implements SysTenantService {

    private final SysTenantMapper sysTenantMapper;
    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysUserDeptMapper sysUserDeptMapper;
    private final SysUserDeptRoleMapper sysUserDeptRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final BUserMembershipMapper bUserMembershipMapper;
    private final ObjectProvider<TenantInitExtension> tenantInitExtensionProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 默认管理员密码
     */
    private static final String DEFAULT_ADMIN_PASSWORD = "123456";

    @Override
    public Page<SysTenant> pageTenant(Page<SysTenant> tenantPage, TenantPageQuery tenantPageQuery) {
        // 租户管理不需要租户过滤，使用忽略模式
        TenantContextHolder.setIgnoreTenant(true);
        try {
            QueryWrapper query = QueryWrapper.create()
                    .where(SysTenant::getTenantName).like(tenantPageQuery.getTenantName())
                    .and(SysTenant::getTenantCode).like(tenantPageQuery.getTenantCode());
            return sysTenantMapper.paginate(tenantPage, query);
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTenant(TenantSaveDTO tenantSaveDTO) {
        SysTenant tenant = BeanExUtils.convert(tenantSaveDTO, SysTenant.class);
        
        // 自动生成租户编码（如果未提供）
        if (!StringUtils.hasText(tenant.getTenantCode())) {
            String tenantCode;
            int maxRetry = 10;
            do {
                tenantCode = TenantCodeGenerator.generate();
                maxRetry--;
            } while (checkCodeExists(tenantCode, null) && maxRetry > 0);
            
            if (maxRetry <= 0) {
                throw ExceptionUtil.bizException("租户编码生成失败，请重试");
            }
            tenant.setTenantCode(tenantCode);
        } else {
            // 检查编码是否已存在
            if (checkCodeExists(tenant.getTenantCode(), null)) {
                throw ExceptionUtil.bizException("租户编码已存在");
            }
        }
        
        // 设置默认状态
        if (tenant.getStatus() == null) {
            tenant.setStatus(TenantStatusEnum.ENABLE);
        }
        
        sysTenantMapper.insert(tenant);
        log.info("创建租户成功：id={}, code={}, name={}", tenant.getId(), tenant.getTenantCode(), tenant.getTenantName());

        // 初始化租户管理员与默认数据（根部门/角色/菜单/关联）
        SysUser admin = initTenantAdmin(tenant);
        initTenantDefaults(tenant, admin);
    }
    
    /**
     * 初始化租户管理员
     */
    private SysUser initTenantAdmin(SysTenant tenant) {
        SysUser admin = new SysUser();
        admin.setTenantId(tenant.getId());
        // 平台统一账号：租户管理员用户名全局唯一
        admin.setUsername("admin_" + tenant.getId());
        admin.setPassword(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD));
        admin.setNickname(tenant.getTenantName() + "管理员");
        admin.setRealName(tenant.getContactName() != null ? tenant.getContactName() : tenant.getTenantName() + "管理员");
        admin.setPhone(StringUtils.hasText(tenant.getContactPhone()) ? tenant.getContactPhone() : null);
        admin.setEmail(StringUtils.hasText(tenant.getContactEmail()) ? tenant.getContactEmail() : null);
        admin.setState(SysUserStateEnum.ENABLE);
        admin.setUserCategory(UserCategoryEnum.B);

        sysUserMapper.insert(admin);
        log.info("初始化租户管理员成功：tenantId={}, username={}, 默认密码={}", tenant.getId(), admin.getUsername(), DEFAULT_ADMIN_PASSWORD);
        return admin;
    }

    /**
     * 初始化租户默认数据：
     * 1. 根部门
     * 2. 默认角色（租户管理员，全部数据权限）
     * 3. 角色菜单（全量菜单）
     * 4. 管理员-部门关联（登录必须）
     * 5. 管理员-部门-角色关联（菜单/权限加载依赖）
     * 6. 管理员-角色全局关联
     * 7. 业务模块扩展初始化
     * <p>
     * 注意：新增数据需归属新租户，因此临时切换租户上下文后再插入（TenantIdFactory 依此填充 tenant_id）
     */
    private void initTenantDefaults(SysTenant tenant, SysUser admin) {
        Long tenantId = tenant.getId();
        Long adminUserId = admin.getId();
        Long createBy = AuthContextHolder.getUser() != null ? AuthContextHolder.getUser().getUserId() : null;

        TenantContextHolder.setTenantId(tenantId);
        try {
            // 1. 创建根部门
            SysDept dept = SysDept.create();
            dept.setParentId(0L);
            dept.setDeptName(tenant.getTenantName());
            dept.setDeptCode(tenant.getTenantCode());
            dept.setSort(0);
            dept.setStatus(DeptStatusEnum.ENABLE);
            sysDeptMapper.insert(dept);
            Long deptId = dept.getId();
            log.info("初始化租户部门成功：tenantId={}, deptId={}, name={}", tenantId, deptId, dept.getDeptName());

            // 2. 创建默认角色（租户管理员，拥有全部数据权限）
            SysRole role = SysRole.create()
                    .setRoleName("租户管理员")
                    .setRoleCode("TENANT_ADMIN")
                    .setRoleDesc("租户默认管理员角色")
                    .setDataScope(DataScopeEnum.ALL)
                    .setCreateTime(LocalDateTime.now());
            sysRoleMapper.insert(role);
            Long roleId = role.getId();
            log.info("初始化租户角色成功：tenantId={}, roleId={}", tenantId, roleId);

            // 3. 分配菜单（菜单为全局共享，管理员分配全量菜单）
            List<Long> menuIds = sysMenuMapper.selectListByQuery(QueryWrapper.create())
                    .stream().map(SysMenu::getId).toList();
            for (Long menuId : menuIds) {
                sysRoleMenuMapper.insert(SysRoleMenu.create()
                        .setRoleId(roleId)
                        .setMenuId(menuId));
            }
            log.info("初始化租户菜单成功：tenantId={}, roleId={}, menuCount={}", tenantId, roleId, menuIds.size());

            // 4. 管理员关联默认部门（登录时 getDefaultDeptId 依赖）
            sysUserDeptMapper.insert(SysUserDept.create()
                    .setUserId(adminUserId)
                    .setDeptId(deptId)
                    .setIsDefault(1));

            // 4.1 平台统一账号：建立商家成员关系
            BUserMembership membership = new BUserMembership();
            membership.setUserId(adminUserId);
            membership.setTenantId(tenantId);
            membership.setStatus(1);
            bUserMembershipMapper.insert(membership);

            // 5. 管理员部门级角色（登录后菜单/权限加载依赖 sys_user_dept_role）
            sysUserDeptRoleMapper.insert(SysUserDeptRole.create()
                    .setUserId(adminUserId)
                    .setDeptId(deptId)
                    .setRoleId(roleId)
                    .setCreateTime(LocalDateTime.now())
                    .setCreateBy(createBy));

            // 6. 管理员全局角色关联（数据完整性）
            sysUserRoleMapper.insert(SysUserRole.create()
                    .setUserId(adminUserId)
                    .setRoleId(roleId));

            // 7. 业务模块扩展初始化
            TenantInitExtension extension = tenantInitExtensionProvider.getIfAvailable();
            if (extension != null) {
                extension.onTenantInitialized(tenantId, tenant.getTenantName(), deptId);
            }

            log.info("初始化租户默认数据完成：tenantId={}, adminUserId={}, deptId={}, roleId={}",
                    tenantId, adminUserId, deptId, roleId);
        } finally {
            TenantContextHolder.clear();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTenant(TenantModifyDTO tenantModifyDTO) {
        // 先查询原记录（获取 version）
        TenantContextHolder.setIgnoreTenant(true);
        try {
            SysTenant existing = sysTenantMapper.selectOneById(tenantModifyDTO.getId());
            if (existing == null) {
                throw ExceptionUtil.bizException("租户不存在");
            }
            
            // 更新字段
            if (StringUtils.hasText(tenantModifyDTO.getTenantName())) {
                existing.setTenantName(tenantModifyDTO.getTenantName());
            }
            if (tenantModifyDTO.getContactName() != null) {
                existing.setContactName(tenantModifyDTO.getContactName());
            }
            if (tenantModifyDTO.getContactPhone() != null) {
                existing.setContactPhone(tenantModifyDTO.getContactPhone());
            }
            if (tenantModifyDTO.getContactEmail() != null) {
                existing.setContactEmail(tenantModifyDTO.getContactEmail());
            }
            if (tenantModifyDTO.getLogo() != null) {
                existing.setLogo(tenantModifyDTO.getLogo());
            }
            if (tenantModifyDTO.getDescription() != null) {
                existing.setDescription(tenantModifyDTO.getDescription());
            }
            if (tenantModifyDTO.getStatus() != null) {
                existing.setStatus(tenantModifyDTO.getStatus());
            }
            if (tenantModifyDTO.getExpireTime() != null) {
                existing.setExpireTime(tenantModifyDTO.getExpireTime());
            }
            if (tenantModifyDTO.getMaxUsers() != null) {
                existing.setMaxUsers(tenantModifyDTO.getMaxUsers());
            }
            
            sysTenantMapper.update(existing);
            log.info("更新租户成功：id={}, name={}", existing.getId(), existing.getTenantName());
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTenant(Serializable serializableId) {
        // 忽略租户过滤
        TenantContextHolder.setIgnoreTenant(true);
        try {
            SysTenant tenant = sysTenantMapper.selectOneById(serializableId);
            if (tenant == null) {
                throw ExceptionUtil.bizException("租户不存在", serializableId);
            }
            
            // 不允许删除默认租户
            if (TenantContextHolder.DEFAULT_TENANT_CODE.equals(tenant.getTenantCode())) {
                throw ExceptionUtil.bizException("不允许删除默认租户");
            }
            
            sysTenantMapper.delete(tenant);
            log.info("删除租户成功：id={}, code={}", tenant.getId(), tenant.getTenantCode());
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }

    @Override
    public SysTenant getByCode(String tenantCode) {
        if (!StringUtils.hasText(tenantCode)) {
            return null;
        }
        // 查询租户时忽略租户过滤
        TenantContextHolder.setIgnoreTenant(true);
        try {
            return sysTenantMapper.selectOneByQuery(
                QueryWrapper.create().eq(SysTenant::getTenantCode, tenantCode)
            );
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }

    @Override
    public TenantInfoVO getTenantInfo(String tenantCode) {
        SysTenant tenant = getByCode(tenantCode);
        if (tenant == null) {
            return null;
        }
        TenantInfoVO vo = new TenantInfoVO();
        vo.setTenantName(tenant.getTenantName());
        vo.setTenantCode(tenant.getTenantCode());
        vo.setLogo(tenant.getLogo());
        return vo;
    }

    @Override
    public SysTenant getById(Long id) {
        if (id == null) {
            return null;
        }
        TenantContextHolder.setIgnoreTenant(true);
        try {
            return sysTenantMapper.selectOneById(id);
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }

    @Override
    public boolean checkCodeExists(String tenantCode, Long excludeId) {
        if (!StringUtils.hasText(tenantCode)) {
            return false;
        }
        TenantContextHolder.setIgnoreTenant(true);
        try {
            QueryWrapper query = QueryWrapper.create()
                    .eq(SysTenant::getTenantCode, tenantCode);
            if (excludeId != null) {
                query.ne(SysTenant::getId, excludeId);
            }
            return sysTenantMapper.selectCountByQuery(query) > 0;
        } finally {
            TenantContextHolder.setIgnoreTenant(false);
        }
    }
}
