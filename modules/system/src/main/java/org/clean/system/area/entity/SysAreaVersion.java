package org.clean.system.area.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 行政区划数据版本。
 * <p>每次导入新的官方区划数据生成一条版本记录，sys_area 中同一 area_code 可保留多个版本。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_area_version")
public class SysAreaVersion extends BaseEntityWithoutTenant<SysAreaVersion> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Schema(description = "数据版本号，如 2026.1")
    private String versionCode;

    @Schema(description = "数据来源")
    private String source;

    @Schema(description = "版本生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "省级数量")
    private Integer provinceCount;

    @Schema(description = "市级数量")
    private Integer cityCount;

    @Schema(description = "区县级数量")
    private Integer districtCount;

    @Schema(description = "导入时间")
    private LocalDateTime importTime;
}
