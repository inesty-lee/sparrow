package org.clean.system.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class EmailCodeLoginDTO extends UserLoginDTO {
    private String email;
    private String emailCode;
}
