package org.clean.system.auth.dto;

import lombok.Data;

@Data
public class UserLoginRespDTO {
    private String userName;
    private String accessToken;
}
