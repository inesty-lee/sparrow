package org.clean.system.area.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.common.core.BaseEntityWithoutTenant;
import org.clean.system.area.enums.AreaStatusEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Table("sys_area")
@Accessors(chain = true)
public class SysArea extends BaseEntityWithoutTenant<SysArea> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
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

    @Schema(description = "数据版本，如 2026.1")
    private String dataVersion;

    @Schema(description = "版本生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "版本失效日期，NULL 表示尚未失效")
    private LocalDate expiredDate;

    @Schema(description = "是否当前版本: 1-是, 0-历史")
    private Integer isCurrent;

    @Schema(description = "子区域")
    @Column(ignore = true)
    private List<SysArea> children;

    @Schema(description = "是否存在子节点（懒加载用）")
    @Column(ignore = true)
    private Boolean hasChildren;

}
