package org.clean.system.config.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

import java.io.Serial;
import java.io.Serializable;

/**
 * 系统参数配置（租户隔离）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_config")
public class SysConfig extends BaseEntity<SysConfig> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Schema(description = "参数ID")
    private Long id;

    @Schema(description = "参数名称")
    private String configName;

    @Schema(description = "参数键")
    private String configKey;

    @Schema(description = "参数值")
    private String configValue;

    @Schema(description = "备注")
    private String remark;
}
