package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "粉丝备注")
public class WeChatFanRemarkDTO {

    private Long id;
    private String remark;
}
