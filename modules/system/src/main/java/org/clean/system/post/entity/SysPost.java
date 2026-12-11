package org.clean.system.post.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;
import org.clean.system.post.enums.PostStatusEnum;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_post")
public class SysPost extends BaseEntity<SysPost> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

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
