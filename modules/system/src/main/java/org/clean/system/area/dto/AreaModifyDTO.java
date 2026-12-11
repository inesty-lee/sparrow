package org.clean.system.area.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.clean.system.area.enums.AreaStatusEnum;

import java.io.Serial;
import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AreaModifyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "区域ID")
    private Long id;

    @Schema(description = "父区域ID")
    private Long parentId;

    @Schema(description = "区域名称")
    private String areaName;

    @Schema(description = "区域编码")
    private String areaCode;

    @Schema(description = "区域级别")
    private Integer level;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private AreaStatusEnum status;

    @Schema(description = "备注")
    private String remark;

}
