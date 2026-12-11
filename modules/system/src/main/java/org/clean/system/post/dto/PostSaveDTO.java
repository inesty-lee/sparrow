package org.clean.system.post.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.post.enums.PostStatusEnum;

import java.io.Serial;
import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PostSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "岗位名称")
    private String postName;

    @Schema(description = "岗位编码")
    private String postCode;

    @Schema(description = "岗位描述")
    private String description;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private PostStatusEnum status;

}
