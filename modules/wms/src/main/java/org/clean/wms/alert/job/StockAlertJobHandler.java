package org.clean.wms.alert.job;

import lombok.RequiredArgsConstructor;
import org.clean.system.job.SysJobHandler;
import org.clean.wms.alert.service.WmsStockAlertService;
import org.springframework.stereotype.Component;

/**
 * 库存预警检查任务处理器
 */
@Component("stockAlertJobHandler")
@RequiredArgsConstructor
public class StockAlertJobHandler implements SysJobHandler {

    private final WmsStockAlertService stockAlertService;

    @Override
    public String desc() {
        return "库存预警检查：每小时扫描库存上下限，生成预警记录";
    }

    @Override
    public String execute(String param) {
        stockAlertService.checkStockAlert();
        return "库存预警检查完成";
    }
}
