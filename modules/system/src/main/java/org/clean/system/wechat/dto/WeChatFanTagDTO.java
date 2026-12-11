package org.clean.system.wechat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "粉丝批量打标签")
public class WeChatFanTagDTO {

    private Long accountId;
    private List<String> openIds;
    private Long tagId;
    /** true-打标签，false-取消标签 */
    private Boolean tagging;
    /** 粉丝最终应拥有的标签集合，传入时以该集合为准 */
    private List<Long> tagIds;
}
