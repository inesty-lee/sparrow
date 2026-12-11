package org.clean.wms.barcode.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "wms_barcode")
public class WmsBarcode extends BaseEntity<WmsBarcode> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String barcode;

    private Integer barcodeType;

    private Long productId;

    private String productName;

    private String spec;

    private String unit;

    private Integer status;
}
