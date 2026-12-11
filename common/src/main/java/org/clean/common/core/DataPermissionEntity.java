package org.clean.common.core;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public abstract class DataPermissionEntity<T extends DataPermissionEntity<T>> extends BaseEntity<T> {

    @Schema(description = "数据归属部门ID（创建时确定，不随人员调动改变）")
    private Long deptId;

//    @Schema(description = "数据归属区域ID（如客户所在大区、门店所在区域）")
//    private Long areaId;

}
