package org.clean.system.user.service;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.user.entity.BUserMembership;
import org.clean.system.user.entity.BUserProfile;
import org.clean.system.user.entity.CUserProfile;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.entity.SysUserSocial;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.mapper.BUserMembershipMapper;
import org.clean.system.user.mapper.BUserProfileMapper;
import org.clean.system.user.mapper.CUserProfileMapper;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.mapper.SysUserSocialMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 平台账号关系服务：
 * 1. 商家成员关系（B 端）
 * 2. 微信等第三方身份绑定
 * 3. C 端账号自动注册
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserMembershipService {

    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final BUserMembershipMapper membershipMapper;
    private final SysUserSocialMapper socialMapper;
    private final CUserProfileMapper cUserProfileMapper;
    private final BUserProfileMapper bUserProfileMapper;

    /**
     * 校验账号是否可以进入指定租户。
     *
     * @param consumerClient true 表示移动端/门户/小程序等消费者入口，允许跨商家使用；
     *                       false 表示管理后台入口，B 端必须有成员关系，C 端禁止登录。
     */
    public boolean canAccessTenant(SysUser user, Long tenantId, boolean consumerClient) {
        if (user == null) {
            return false;
        }
        if (consumerClient) {
            return true;
        }
        UserCategoryEnum category = user.getUserCategory();
        if (category == UserCategoryEnum.PLATFORM) {
            return true;
        }
        if (category == UserCategoryEnum.C) {
            return false;
        }
        // B 端或历史账号（未设置类型）必须有商家成员关系
        return hasMembership(user.getId(), tenantId);
    }

    public boolean hasMembership(Long userId, Long tenantId) {
        if (userId == null || tenantId == null) {
            return false;
        }
        return membershipMapper.selectCountByQuery(QueryWrapper.create()
                .eq(BUserMembership::getUserId, userId)
                .eq(BUserMembership::getTenantId, tenantId)
                .eq(BUserMembership::getStatus, 1)) > 0;
    }

    public List<Long> getTenantIds(Long userId) {
        return membershipMapper.selectListByQuery(QueryWrapper.create()
                        .eq(BUserMembership::getUserId, userId)
                        .eq(BUserMembership::getStatus, 1))
                .stream()
                .map(BUserMembership::getTenantId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * 当前操作者可见的用户ID列表。
     * 平台账号返回 null（不做限制）；B 端管理员只返回当前商家成员；其他返回空列表。
     */
    public List<Long> getAccessibleUserIds() {
        SessionUser current = AuthContextHolder.getUser();
        if (current != null && UserCategoryEnum.PLATFORM.getCode().equals(current.getUserCategory())) {
            return null;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return List.of();
        }
        return membershipMapper.selectListByQuery(QueryWrapper.create()
                        .eq(BUserMembership::getTenantId, tenantId)
                        .eq(BUserMembership::getStatus, 1))
                .stream()
                .map(BUserMembership::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * 当前操作者是否可以管理目标账号。
     */
    public boolean canManageUser(Long targetUserId) {
        if (targetUserId == null) {
            return false;
        }
        SessionUser current = AuthContextHolder.getUser();
        if (current == null) {
            return false;
        }
        if (UserCategoryEnum.PLATFORM.getCode().equals(current.getUserCategory())) {
            return true;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        return tenantId != null && hasMembership(targetUserId, tenantId);
    }

    public boolean isPlatformOperator() {
        SessionUser current = AuthContextHolder.getUser();
        return current != null && UserCategoryEnum.PLATFORM.getCode().equals(current.getUserCategory());
    }

    /**
     * 校验部门是否属于当前操作者可用的租户，防止跨租户绑定。
     */
    public void validateDeptScope(Collection<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds) || isPlatformOperator()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("当前租户上下文缺失");
        }
        boolean ignoreTenant = TenantContextHolder.isIgnoreTenant();
        TenantContextHolder.setIgnoreTenant(true);
        try {
            List<SysDept> depts = sysDeptMapper.selectListByIds(deptIds);
            boolean invalid = depts.stream()
                    .anyMatch(dept -> !tenantId.equals(dept.getTenantId()));
            if (invalid) {
                throw new BusinessException("无权使用其他租户的部门");
            }
        } finally {
            TenantContextHolder.setIgnoreTenant(ignoreTenant);
        }
    }

    /**
     * 根据部门解析唯一归属商家，用于邀请加入租户。
     */
    public Long resolveDeptTenant(Collection<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds)) {
            throw new BusinessException("请选择要加入的部门");
        }
        boolean ignoreTenant = TenantContextHolder.isIgnoreTenant();
        TenantContextHolder.setIgnoreTenant(true);
        try {
            Set<Long> tenantIds = sysDeptMapper.selectListByIds(deptIds).stream()
                    .map(SysDept::getTenantId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (tenantIds.size() != 1) {
                throw new BusinessException("所选部门必须属于同一商家");
            }
            return tenantIds.iterator().next();
        } finally {
            TenantContextHolder.setIgnoreTenant(ignoreTenant);
        }
    }

    /**
     * 根据用户关联部门同步商家成员关系。
     * 部门所属租户即商家；移除不再关联的商家，补充新增的商家。
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncMemberships(Long userId, Collection<Long> deptIds) {
        if (userId == null || deptIds == null) {
            return;
        }
        // C 端用户没有部门/商家成员关系，防止误绑
        SysUser account = sysUserMapper.selectOneById(userId);
        if (account != null && account.getUserCategory() == UserCategoryEnum.C) {
            membershipMapper.physicalDeleteByUserId(userId);
            return;
        }
        Set<Long> tenantIds = new HashSet<>();
        if (!CollectionUtils.isEmpty(deptIds)) {
            boolean ignoreTenant = TenantContextHolder.isIgnoreTenant();
            TenantContextHolder.setIgnoreTenant(true);
            try {
                List<SysDept> depts = sysDeptMapper.selectListByIds(deptIds);
                depts.stream()
                        .map(SysDept::getTenantId)
                        .filter(Objects::nonNull)
                        .forEach(tenantIds::add);
            } finally {
                TenantContextHolder.setIgnoreTenant(ignoreTenant);
            }
        }

        if (tenantIds.isEmpty()) {
            membershipMapper.physicalDeleteByUserId(userId);
            return;
        }

        membershipMapper.physicalDeleteByUserIdAndTenantNotIn(userId, tenantIds);

        for (Long tenantId : tenantIds) {
            addMembership(userId, tenantId);
        }
    }

    public void addMembership(Long userId, Long tenantId) {
        if (userId == null || tenantId == null) {
            return;
        }
        long count = membershipMapper.selectCountByQuery(QueryWrapper.create()
                .eq(BUserMembership::getUserId, userId)
                .eq(BUserMembership::getTenantId, tenantId));
        if (count > 0) {
            return;
        }
        BUserMembership membership = new BUserMembership();
        membership.setUserId(userId);
        membership.setTenantId(tenantId);
        membership.setStatus(1);
        membershipMapper.insert(membership);
    }

    public void removeAllForUser(Long userId) {
        if (userId == null) {
            return;
        }
        membershipMapper.physicalDeleteByUserId(userId);
        socialMapper.physicalDeleteByUserId(userId);
        cUserProfileMapper.physicalDeleteByUserId(userId);
        bUserProfileMapper.physicalDeleteByUserId(userId);
    }

    public SysUserSocial findSocialByAppOpen(String appId, String openId) {
        if (!StringUtils.hasText(appId) || !StringUtils.hasText(openId)) {
            return null;
        }
        return socialMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysUserSocial::getAppId, appId)
                .eq(SysUserSocial::getOpenId, openId));
    }

    public SysUserSocial findSocialByUnionId(String unionId) {
        if (!StringUtils.hasText(unionId)) {
            return null;
        }
        List<SysUserSocial> list = socialMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysUserSocial::getUnionId, unionId)
                .orderBy(SysUserSocial::getId, true));
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 绑定第三方身份；同一应用 openId 已存在时直接返回已有绑定。
     */
    public SysUserSocial bindSocial(Long userId, String provider, String appType, String appId,
                                    String openId, String unionId, String nickname, String avatar) {
        SysUserSocial exists = findSocialByAppOpen(appId, openId);
        if (exists != null) {
            return exists;
        }
        SysUserSocial social = new SysUserSocial();
        social.setUserId(userId);
        social.setProvider(StringUtils.hasText(provider) ? provider : "WECHAT");
        social.setAppType(appType);
        social.setAppId(appId);
        social.setOpenId(openId);
        social.setUnionId(unionId);
        social.setNickname(nickname);
        social.setAvatar(avatar);
        social.setBindTime(LocalDateTime.now());
        social.setLastLoginTime(LocalDateTime.now());
        socialMapper.insert(social);
        return social;
    }

    /**
     * 手机号登录时按手机号取账号；不存在则自动创建 C 端账号。
     */
    @Transactional(rollbackFor = Exception.class)
    public SysUser findOrRegisterConsumerByPhone(String phone, String nickname) {
        SysUser user = sysUserMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysUser::getPhone, phone));
        if (user != null) {
            return user;
        }
        SysUser consumer = new SysUser();
        consumer.setPhone(phone);
        consumer.setNickname(StringUtils.hasText(nickname) ? nickname : defaultNickname(phone));
        consumer.setUserCategory(UserCategoryEnum.C);
        consumer.setState(SysUserStateEnum.ENABLE);
        // 平台统一账号：C 端账号归属平台租户，不绑定具体商家
        consumer.setTenantId(TenantContextHolder.DEFAULT_TENANT_ID);
        sysUserMapper.insert(consumer);
        ensureConsumerProfile(consumer.getId(), "PHONE");
        log.info("手机号自动注册 C 端账号成功: userId={}, phone={}", consumer.getId(), phone);
        return consumer;
    }

    /**
     * 微信首次登录时创建 C 端账号。
     */
    @Transactional(rollbackFor = Exception.class)
    public SysUser createConsumerByWeChat(String nickname, String avatar) {
        SysUser consumer = new SysUser();
        consumer.setNickname(StringUtils.hasText(nickname) ? nickname : "微信用户");
        consumer.setAvatar(avatar);
        consumer.setUserCategory(UserCategoryEnum.C);
        consumer.setState(SysUserStateEnum.ENABLE);
        consumer.setTenantId(TenantContextHolder.DEFAULT_TENANT_ID);
        sysUserMapper.insert(consumer);
        ensureConsumerProfile(consumer.getId(), "WECHAT");
        log.info("微信首次登录自动创建 C 端账号成功: userId={}", consumer.getId());
        return consumer;
    }

    public void touchSocialLogin(Long socialId) {
        if (socialId == null) {
            return;
        }
        SysUserSocial update = new SysUserSocial();
        update.setId(socialId);
        update.setLastLoginTime(LocalDateTime.now());
        socialMapper.update(update);
    }

    private void ensureConsumerProfile(Long userId, String source) {
        if (cUserProfileMapper.selectOneById(userId) != null) {
            return;
        }
        CUserProfile profile = new CUserProfile();
        profile.setUserId(userId);
        profile.setPoints(0);
        profile.setMarketingOptIn(0);
        profile.setRegisterSource(source);
        cUserProfileMapper.insert(profile);
    }

    private String defaultNickname(String phone) {
        if (phone != null && phone.length() >= 4) {
            return "用户" + phone.substring(phone.length() - 4);
        }
        return "新用户";
    }
}
