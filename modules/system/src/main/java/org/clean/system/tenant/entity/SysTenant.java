package org.clean.system.tenant.entity;


import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;
import org.clean.system.tenant.enums.TenantStatusEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_tenant")
public class SysTenant extends BaseEntityWithoutTenant<SysTenant> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    
    @Id
    private Long id;
    
    @Schema(description = "租户名称")
    private String tenantName;
    
    @Schema(description = "租户编码")
    private String tenantCode;
    
    @Schema(description = "联系人姓名")
    private String contactName;
    
    @Schema(description = "联系人手机号")
    private String contactPhone;
    
    @Schema(description = "联系人邮箱")
    private String contactEmail;
    
    @Schema(description = "租户Logo")
    private String logo;
    
    @Schema(description = "租户描述")
    private String description;
    
    @Schema(description = "状态：0-禁用，1-启用")
    private TenantStatusEnum status;
    
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;
    
    @Schema(description = "最大用户数限制")
    private Integer maxUsers;

}
