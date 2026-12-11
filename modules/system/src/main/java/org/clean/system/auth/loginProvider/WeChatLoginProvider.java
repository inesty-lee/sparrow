package org.clean.system.auth.loginProvider;

import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.LoginType;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.dto.WeChatLoginDTO;
import org.clean.system.auth.wechat.WeChatAuthService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.entity.SysUserSocial;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.service.UserMembershipService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 微信登录提供者：小程序 / 公众号 / App。
 * <p>服务端用 code 换取 openId/unionId，再按绑定表查找平台账号；
 * 首次登录自动创建 C 端账号并绑定。
 */
@Component
@RequiredArgsConstructor
public class WeChatLoginProvider extends AbstractLoginProvider {

    private final SysUserMapper sysUserMapper;
    private final WeChatAuthService weChatAuthService;
    private final UserMembershipService userMembershipService;

    @Override
    protected void preAuthenticationCheck(UserLoginDTO loginDTO) {
        WeChatLoginDTO dto = (WeChatLoginDTO) loginDTO;
        if (!StringUtils.hasText(dto.getCode())) {
            throw new BusinessException("微信登录code不能为空");
        }
    }

    @Override
    protected SysUser authenticate(UserLoginDTO loginDTO) {
        WeChatLoginDTO dto = (WeChatLoginDTO) loginDTO;
        WeChatAuthService.WeChatSession session =
                weChatAuthService.code2Session(dto.getAppType(), dto.getAppId(), dto.getCode());

        SysUser user = null;
        SysUserSocial social = userMembershipService.findSocialByAppOpen(session.appId(), session.openId());

        if (social != null) {
            user = sysUserMapper.selectOneById(social.getUserId());
            if (user != null) {
                userMembershipService.touchSocialLogin(social.getId());
            }
        }

        if (user == null && StringUtils.hasText(session.unionId())) {
            SysUserSocial unionSocial = userMembershipService.findSocialByUnionId(session.unionId());
            if (unionSocial != null) {
                user = sysUserMapper.selectOneById(unionSocial.getUserId());
                if (user != null) {
                    userMembershipService.bindSocial(user.getId(), "WECHAT",
                            dto.getAppType(), session.appId(), session.openId(), session.unionId(),
                            dto.getNickname(), dto.getAvatar());
                }
            }
        }

        if (user == null) {
            // 商家端小程序不允许自动创建 C 端账号，必须先绑定现有商家员工账号
            if (loginDTO.getRealm() == AuthRealm.B) {
                throw new BusinessException("当前微信未绑定商家账号，请先联系管理员绑定后再登录");
            }
            user = userMembershipService.createConsumerByWeChat(dto.getNickname(), dto.getAvatar());
            userMembershipService.bindSocial(user.getId(), "WECHAT",
                    dto.getAppType(), session.appId(), session.openId(), session.unionId(),
                    dto.getNickname(), dto.getAvatar());
        }

        if (user.getState() == SysUserStateEnum.DISABLE) {
            throw new BusinessException("账号已禁用");
        }
        return user;
    }

    @Override
    protected String getLoginUsername(UserLoginDTO loginDTO) {
        return "wechat";
    }

    @Override
    public boolean supports(LoginType loginType) {
        return loginType == LoginType.WECHAT_MINI_PROGRAM
                || loginType == LoginType.WECHAT_MP
                || loginType == LoginType.WECHAT_APP;
    }
}
