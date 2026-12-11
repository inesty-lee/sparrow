package org.clean.common.core;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class SystemConfigProp {

    @Value("${system.login.passwordEncrypt}")
    private boolean passwordEncrypt;
    @Value("${system.login.passwordEncryptKey}")
    private String passwordEncryptKey;
    @Value("${system.login.Algorithm}")
    private String Algorithm;
}
