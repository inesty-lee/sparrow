package org.clean.system.user.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户分页查询参数")
public class UserPageQuery {

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实名称")
    private String realName;

    @Schema(description = "账号类型: PLATFORM/B/C；为空时默认排除 C 端")
    private String userCategory;

    @Schema(description = "状态: 0-禁用, 1-正常")
    private Integer state;

    @Schema(description = "部门ID")
    private Long deptId;
}
