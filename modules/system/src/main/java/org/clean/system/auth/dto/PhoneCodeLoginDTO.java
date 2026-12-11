package org.clean.system.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class PhoneCodeLoginDTO extends UserLoginDTO {
    private String phone;
    private String smsCode;
}
