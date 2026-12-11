package org.clean.system.export.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Table("sys_export_template")
public class SysExportTemplate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Column(tenantId = true)
    private Long tenantId;

    private String templateName;

    private String moduleType;

    private Long userId;

    private Integer isDefault;

    private String columnConfig;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
