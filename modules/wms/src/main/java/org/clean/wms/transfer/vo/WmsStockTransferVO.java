package org.clean.wms.transfer.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WmsStockTransferVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String transferNo;
    private Long fromWarehouseId;
    private Long toWarehouseId;
    private LocalDate transferDate;
    private Integer status;
    private String createUser;
    private String approveUser;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createTime;
    private List<WmsStockTransferDetailVO> details;
}
