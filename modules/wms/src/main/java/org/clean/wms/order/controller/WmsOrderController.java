package org.clean.wms.order.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.wms.order.dto.WmsOrderCreateDTO;
import org.clean.wms.order.service.WmsOrderService;
import org.clean.wms.order.vo.WmsOrderStatsVO;
import org.clean.wms.order.vo.WmsOrderVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("wms/order")
@RequiredArgsConstructor
@Tag(name = "订单管理")
public class WmsOrderController {

    private final WmsOrderService orderService;

    @GetMapping("page")
    @Operation(summary = "订单分页")
    public R<Page<WmsOrderVO>> page(Page<WmsOrderVO> page, Integer status) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(orderService.page(userId, page, status));
    }

    @GetMapping("list")
    @Operation(summary = "订单列表(管理端)")
    public R<Page<WmsOrderVO>> list(Page<WmsOrderVO> page, Integer status) {
        return R.ok(orderService.adminPage(page, status));
    }

    @GetMapping("{id}")
    @Operation(summary = "订单详情")
    public R<WmsOrderVO> getById(@PathVariable Long id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(orderService.getById(userId, id));
    }

    @PostMapping
    @Operation(summary = "创建订单")
    @OperateType.Log(title = "创建订单", operateType = OperateType.INSERT, module = "wms", targetType = "order")
    public R<WmsOrderVO> create(@RequestBody WmsOrderCreateDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(orderService.create(userId, dto));
    }

    @PostMapping("confirm/{id}")
    @Operation(summary = "确认订单")
    @OperateType.Log(title = "确认订单", operateType = OperateType.UPDATE, module = "wms", targetType = "order")
    public R<?> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return R.ok("确认成功");
    }

    @PostMapping("complete/{id}")
    @Operation(summary = "完成订单")
    @OperateType.Log(title = "完成订单", operateType = OperateType.UPDATE, module = "wms", targetType = "order")
    public R<?> complete(@PathVariable Long id) {
        orderService.complete(id);
        return R.ok("完成成功");
    }

    @PostMapping("cancel/{id}")
    @Operation(summary = "取消订单")
    @OperateType.Log(title = "取消订单", operateType = OperateType.UPDATE, module = "wms", targetType = "order")
    public R<?> cancel(@PathVariable Long id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        orderService.cancel(userId, id);
        return R.ok("取消成功");
    }

    @GetMapping("mine")
    @Operation(summary = "我的订单")
    public R<Page<WmsOrderVO>> mine(Page<WmsOrderVO> page, Integer status) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(orderService.page(userId, page, status));
    }

    @GetMapping("stats")
    @Operation(summary = "订单统计")
    public R<WmsOrderStatsVO> stats() {
        return R.ok(orderService.getStats());
    }
}
