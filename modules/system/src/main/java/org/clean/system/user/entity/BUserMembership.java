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
 * 平台账号-商家成员关系。
 * <p>平台账号不属于任何单一商家；B 端账号通过本表声明可以进入哪些商家。
 * C 端账号不需要成员关系，可跨商家使用。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("b_user_membership")
public class BUserMembership extends BaseEntityWithoutTenant<BUserMembership> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Long id;

    @Schema(description = "平台账号ID")
    private Long userId;

    @Schema(description = "商家租户ID")
    private Long tenantId;

    @Schema(description = "工号")
    private String employeeNo;

    @Schema(description = "状态: 0-禁用, 1-正常")
    private Integer status;

    @Schema(description = "加入日期")
    private LocalDate joinDate;
}
