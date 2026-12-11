package org.clean.system.user.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * B 端用户档案（与平台账号一对一）。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("b_user_profile")
public class BUserProfile extends BaseEntityWithoutTenant<BUserProfile> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.None)
    @Schema(description = "平台账号ID")
    private Long userId;

    @Schema(description = "工号")
    private String employeeNo;

    @Schema(description = "职位")
    private String position;

    @Schema(description = "入职日期")
    private LocalDate joinDate;
}
