package org.clean.system.dict.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.dict.enums.DictStatusEnum;

import java.io.Serial;
import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DictModifyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字典ID")
    private Long id;

    @Schema(description = "父字典ID")
    private Long parentId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "字典标签")
    private String dictLabel;

    @Schema(description = "字典值")
    private String dictValue;

    @Schema(description = "样式属性")
    private String cssClass;

    @Schema(description = "字典样式")
    private String dictStyle;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private DictStatusEnum status;

    @Schema(description = "备注")
    private String remark;

}
