package org.clean.system.user.service;

import com.mybatisflex.core.query.QueryWrapper;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.mapper.BUserMembershipMapper;
import org.clean.system.user.mapper.BUserProfileMapper;
import org.clean.system.user.mapper.CUserProfileMapper;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.mapper.SysUserSocialMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserMembershipServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;
    @Mock
    private SysDeptMapper sysDeptMapper;
    @Mock
    private BUserMembershipMapper membershipMapper;
    @Mock
    private SysUserSocialMapper socialMapper;
    @Mock
    private CUserProfileMapper cUserProfileMapper;
    @Mock
    private BUserProfileMapper bUserProfileMapper;

    @InjectMocks
    private UserMembershipService userMembershipService;

    @Test
    void 平台账号可进入任意租户() {
        assertTrue(userMembershipService.canAccessTenant(user(UserCategoryEnum.PLATFORM), 100L, false));
    }

    @Test
    void C端账号不能进入管理后台() {
        assertFalse(userMembershipService.canAccessTenant(user(UserCategoryEnum.C), 100L, false));
    }

    @Test
    void 消费者入口允许C端账号访问() {
        assertTrue(userMembershipService.canAccessTenant(user(UserCategoryEnum.C), 100L, true));
    }

    @Test
    void B端账号必须有成员关系() {
        when(membershipMapper.selectCountByQuery(any(QueryWrapper.class))).thenReturn(1L);
        assertTrue(userMembershipService.canAccessTenant(user(UserCategoryEnum.B), 100L, false));
    }

    @Test
    void B端账号无成员关系时拒绝访问() {
        when(membershipMapper.selectCountByQuery(any(QueryWrapper.class))).thenReturn(0L);
        assertFalse(userMembershipService.canAccessTenant(user(UserCategoryEnum.B), 100L, false));
    }

    @Test
    void 空账号或空租户直接拒绝() {
        assertFalse(userMembershipService.canAccessTenant(null, 100L, false));
        assertFalse(userMembershipService.hasMembership(1L, null));
    }

    private SysUser user(UserCategoryEnum category) {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUserCategory(category);
        return user;
    }
}
