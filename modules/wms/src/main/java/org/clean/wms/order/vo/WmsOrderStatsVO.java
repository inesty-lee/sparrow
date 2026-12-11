package org.clean.wms.order.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class WmsOrderStatsVO implements Serializable {

    private Integer todayOrders;

    private Integer pendingOrders;

    private Integer lowStock;
}
