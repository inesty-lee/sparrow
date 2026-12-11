package org.clean.system.auth.loginProvider;

import org.clean.common.secure.LoginType;
import org.clean.system.auth.dto.UserLoginDTO;
import org.clean.system.auth.vo.TokenVO;

public interface LoginProvider {

    TokenVO login(UserLoginDTO loginDTO);

    boolean supports(LoginType loginType);
}
