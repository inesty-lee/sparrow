package org.clean.system.auth.loginProvider;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.ClientType;
import org.clean.common.secure.LoginType;
import org.clean.system.auth.dto.PhoneCodeLoginDTO;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.service.SmsCodeService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.stereotype.Component;

/**
 * 手机号 + 短信验证码登录提供者
 * 验证码在预校验阶段消费（一次性），用户按 租户 + 手机号 唯一定位
 */
@Component
@RequiredArgsConstructor
public class SmsLoginProvider extends AbstractLoginProvider {

    private final SysUserMapper sysUserMapper;
    private final SmsCodeService smsCodeService;

    @Override
    protected void preAuthenticationCheck(UserLoginDTO loginDTO) {
        PhoneCodeLoginDTO dto = (PhoneCodeLoginDTO) loginDTO;
        if (StringUtils.isEmpty(dto.getPhone()) || StringUtils.isEmpty(dto.getSmsCode())) {
            throw new BusinessException("请输入手机号和短信验证码");
        }
        if (!dto.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请输入正确的手机号");
        }
        // 一次性校验：无论对错立即失效
        smsCodeService.verifyCode(dto.getPhone(), dto.getSmsCode());
    }

    @Override
    protected SysUser authenticate(UserLoginDTO loginDTO) {
        PhoneCodeLoginDTO dto = (PhoneCodeLoginDTO) loginDTO;

        // 平台统一账号：手机号全局唯一（uk_phone），按手机号全局定位，
        // 是否能进入当前租户由父类的 validateClientAccess 校验
        SysUser user = sysUserMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysUser::getPhone, dto.getPhone()));
        if (user == null) {
            // 平台统一账号：仅消费者入口允许手机号自动注册；管理后台仍要求账号已存在
            if (loginDTO.getClientType() == ClientType.ADMIN) {
                throw new BusinessException("该手机号尚未注册");
            }
            user = userMembershipService.findOrRegisterConsumerByPhone(dto.getPhone(), null);
        }
        if (user.getState() == SysUserStateEnum.DISABLE) {
            throw new BusinessException("账号已禁用");
        }
        return user;
    }

    @Override
    protected String getLoginUsername(UserLoginDTO loginDTO) {
        if (loginDTO instanceof PhoneCodeLoginDTO) {
            return ((PhoneCodeLoginDTO) loginDTO).getPhone();
        }
        return "unknown";
    }

    @Override
    public boolean supports(LoginType loginType) {
        return loginType != null && loginType.equals(LoginType.PHONE_SMS);
    }
}
