package org.clean.system.auth.loginProvider;

import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.log.LoginLogHelper;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.AuthRealmManager;
import org.clean.common.secure.ClientType;
import org.clean.common.secure.LoginType;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.service.LoginAttemptService;
import org.clean.system.auth.vo.TokenVO;
import org.clean.system.datapermission.DataPermissionService;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.enums.DeptStatusEnum;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.tenant.entity.SysTenant;
import org.clean.system.tenant.enums.TenantStatusEnum;
import org.clean.system.tenant.service.SysTenantService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.service.UserDeptSwitchService;
import org.clean.system.user.service.UserMembershipService;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public abstract class AbstractLoginProvider implements LoginProvider {

    @Resource
    protected SysTenantService sysTenantService;
    
    @Resource
    protected SysUserDeptMapper userDeptMapper;
    
    @Resource
    protected SysDeptMapper deptMapper;
    
    @Resource
    protected UserDeptSwitchService userDeptSwitchService;

    @Resource
    protected DataPermissionService dataPermissionService;

    @Resource
    protected UserMembershipService userMembershipService;

    @Resource
    protected LoginAttemptService loginAttemptService;

    /**
     * 生成轻量的user session ,并且返回token信息
     */
    @Override
    public TokenVO login(UserLoginDTO loginDTO) {
        long startTime = System.currentTimeMillis();
        log.info("login start >>>:{}", loginDTO);
        SysUser sysUser;
        SysTenant tenant;
        try {
            // 1. 验证租户
            tenant = validateTenant(loginDTO.getTenantCode());
            // 2. 设置租户上下文
            TenantContextHolder.setTenantId(tenant.getId());
            TenantContextHolder.setTenantCode(tenant.getTenantCode());
            // 3. 校验参数
            preAuthenticationCheck(loginDTO);
            // 4. 认证登录（在租户上下文中查询用户）
            sysUser = authenticate(loginDTO);
            // 4.0 账号锁定校验：短信/微信等入口同样受锁定策略约束
            loginAttemptService.assertNotLocked(sysUser);
            // 4.1 校验账号是否可以进入当前租户（B端需商家成员关系，C端仅允许消费者入口）
            validateClientAccess(sysUser, loginDTO, tenant.getId());
            // 5. 创建 SessionUser（包含租户ID）
            AuthRealm realm = loginDTO.getRealm() == null ? AuthRealm.ADMIN : loginDTO.getRealm();
            boolean consumerClient = realm == AuthRealm.C;
            SessionUser sessionUser = createSessionUser(sysUser, tenant.getId(), consumerClient);
            if (loginDTO.getClientType() != null) {
                sessionUser.setClientType(loginDTO.getClientType().getCode());
            }
            sessionUser.setClientId(loginDTO.getClientId());
            sessionUser.setRealm(realm.getCode());
            // 6. 登录到对应认证域并保存到 Session
            AuthContextHolder.login(realm, sessionUser);
            // 6.1 加载数据权限
            dataPermissionService.loadDataPermission(sysUser.getId());
            // 7. 生成 token
            String accessToken = generateAccessToken(realm);
            // 8. 记录登录成功日志
            LoginLogHelper.recordLoginSuccess(sysUser.getId(), sysUser.getUsername(),
                    System.currentTimeMillis() - startTime);
            // 9. 返回 token
            log.info("login end, userId:{}, tenantId:{}, realm:{}, token generated",
                    sysUser.getId(), tenant.getId(), realm.getCode());
            return new TokenVO(accessToken, AuthRealmManager.tokenName(realm),
                    realm.getCode(), loginDTO.getClientId());
        } catch (Exception e) {
            // 记录登录失败日志
            String username = getLoginUsername(loginDTO);
            LoginLogHelper.recordLoginFailed(username, e.getMessage(),
                    System.currentTimeMillis() - startTime);
            throw e;
        } finally {
            // 清除租户上下文（登录成功后由 Session 保存）
            TenantContextHolder.clear();
        }
    }

    /**
     * 验证租户
     */
    protected SysTenant validateTenant(String tenantCode) {
        // 如果没有传租户编码，使用默认租户
        if (!StringUtils.hasText(tenantCode)) {
            tenantCode = TenantContextHolder.DEFAULT_TENANT_CODE;
        }
        
        SysTenant tenant = sysTenantService.getByCode(tenantCode);
        if (tenant == null) {
            throw new BusinessException("租户不存在或已被禁用");
        }
        
        // 检查租户状态
        if (tenant.getStatus() != TenantStatusEnum.ENABLE) {
            throw new BusinessException("租户不存在或已被禁用");
        }
        
        // 检查租户是否过期
        if (tenant.getExpireTime() != null && tenant.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("租户已过期");
        }
        
        return tenant;
    }

    /**
     * 获取登录用户名（用于记录失败日志）
     */
    protected String getLoginUsername(UserLoginDTO loginDTO) {
        return "unknown";
    }

    /**
     * 校验账号是否可以进入当前租户。
     * <p>管理后台：平台账号可直接进入；B 端必须有商家成员关系；C 端禁止登录。
     * <p>移动端/门户/小程序：允许任意启用租户，便于 C 端跨商家使用。
     */
    protected void validateClientAccess(SysUser user, UserLoginDTO loginDTO, Long tenantId) {
        AuthRealm realm = loginDTO.getRealm();
        boolean consumerClient = realm == AuthRealm.C
                || (realm == null && loginDTO.getClientType() != null
                    && loginDTO.getClientType() != ClientType.ADMIN);
        if (userMembershipService.canAccessTenant(user, tenantId, consumerClient)) {
            return;
        }
        if (user.getUserCategory() == UserCategoryEnum.C) {
            throw new BusinessException(realm == AuthRealm.B
                    ? "当前微信绑定的是消费者账号，无法登录商家端"
                    : "C端账号不能登录管理后台");
        }
        throw new BusinessException("当前账号不属于该租户，请联系管理员");
    }

    /**
     * 创建 SessionUser（包含租户ID和默认部门ID）
     */
    private SessionUser createSessionUser(SysUser sysUser, Long tenantId, boolean consumerClient) {
        String userCategory = sysUser.getUserCategory() != null
                ? sysUser.getUserCategory().getCode() : null;
        SessionUser sessionUser = SessionUser.of(
            sysUser.getId(),
            tenantId,
            sysUser.getUsername(),
            sysUser.getNickname(),
            sysUser.getRealName(),
            sysUser.getPhone(),
            sysUser.getEmail(),
            sysUser.getAvatar(),
            userCategory
        );
        
        // 管理后台设置默认部门；消费者入口不加载 B 端部门上下文
        Long defaultDeptId = consumerClient ? null : getDefaultDeptId(sysUser);
        sessionUser.setDeptId(defaultDeptId);
        
        return sessionUser;
    }
    
    /**
     * 获取用户的默认部门ID
     * 规则：优先使用用户标记的默认部门，其次使用第一个关联部门；
     * C 端和平台账号允许没有部门，B 端仍要求关联部门。
     */
    protected Long getDefaultDeptId(SysUser sysUser) {
        Long userId = sysUser.getId();
        List<SysUserDept> userDeptList = userDeptMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserDept::getUserId, userId)
        );
        if (CollectionUtils.isEmpty(userDeptList)) {
            if (sysUser.getUserCategory() == UserCategoryEnum.C
                    || sysUser.getUserCategory() == UserCategoryEnum.PLATFORM) {
                return null;
            }
            throw new BusinessException("用户没有关联部门,请联系管理员");
        }
        // 获取默认的部门ID
        Long deptId = null;
        SysUserDept sysUserDept = userDeptList.stream().filter(userDept -> Objects.equals(userDept.getIsDefault(), 1)).findFirst().orElse(null);
        if (sysUserDept != null) {
            deptId = sysUserDept.getDeptId();
            log.debug("用户使用默认部门登录：{}", deptId);
        }else {
            // 没有默认的，获取第一个
            deptId = userDeptList.get(0).getDeptId();
            log.debug("用户无默认部门，使用随机部门登录：{}", deptId);
        }
        SysDept dept = deptMapper.selectOneById(deptId);
        if (dept == null || dept.getStatus() != DeptStatusEnum.ENABLE) {
            throw new BusinessException("部门不存在或已被禁用");
        }
        return deptId;
    }

    
    protected abstract void preAuthenticationCheck(UserLoginDTO loginDTO);
    protected abstract SysUser authenticate(UserLoginDTO loginDTO);

    private String generateAccessToken(AuthRealm realm) {
        return AuthRealmManager.logic(realm).getTokenValue();
    }

    @Override
    public abstract boolean supports(LoginType loginType);
}
