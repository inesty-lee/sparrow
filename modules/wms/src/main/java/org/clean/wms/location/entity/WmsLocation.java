package org.clean.wms.location.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_location")
public class WmsLocation extends BaseEntity<WmsLocation> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long warehouseId;

    private String locationCode;

    private String locationName;

    private String zone;

    private String shelf;

    private String layer;

    private String position;

    private Integer locationType;

    private Integer status;

    private String remark;
}
