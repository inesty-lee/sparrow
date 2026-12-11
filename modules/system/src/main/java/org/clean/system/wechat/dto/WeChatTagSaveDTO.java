package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公众号标签保存DTO")
public class WeChatTagSaveDTO {

    private Long id;
    private Long accountId;
    private Long tagId;
    private String name;
}
