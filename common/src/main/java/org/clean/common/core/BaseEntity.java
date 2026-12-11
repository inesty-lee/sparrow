package org.clean.common.core;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.core.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.enums.DataDeleteEnum;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
public abstract class BaseEntity<T extends BaseEntity<T>> extends Model<T> {

    @Schema(description="创建时间")
    private LocalDateTime createTime;
    @Schema(description="更新时间")
    private LocalDateTime updateTime;
    @Schema(description="创建人")
    private Long createBy;
    @Schema(description="更新人")
    private Long updateBy;
    @Schema(description = "是否删除")
    @Column(isLogicDelete = true)  // 标注为逻辑删除字段
    private DataDeleteEnum deleted = DataDeleteEnum.NO;
    @Column(version = true)
    @Schema(description = "乐观锁标记字段")
    private Long version;

    private String remark;

    @Schema(description = "租户ID")
    @Column(tenantId = true)
    private Long tenantId;

}
