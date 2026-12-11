package org.clean.system.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "修改密码DTO")
public class ModifyPasswordDTO {

    @Schema(description = "原密码")
    @NotBlank(message = "请输入原密码")
    private String oldPassword;

    @Schema(description = "新密码")
    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 20, message = "密码长度为6-20位")
    private String newPassword;
}
