package org.clean.wms.cart.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.wms.cart.dto.WmsCartAddDTO;
import org.clean.wms.cart.dto.WmsCartUpdateDTO;
import org.clean.wms.cart.service.WmsCartService;
import org.clean.wms.cart.vo.WmsCartVO;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/cart")
@RequiredArgsConstructor
@Tag(name = "购物车管理")
public class WmsCartController {

    private final WmsCartService cartService;

    @GetMapping
    @Operation(summary = "获取购物车列表")
    public R<List<WmsCartVO>> list() {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(cartService.list(userId));
    }

    @PostMapping("add")
    @Operation(summary = "加入购物车")
    @OperateType.Log(title = "加入购物车", operateType = OperateType.INSERT, module = "wms", targetType = "cart")
    public R<?> add(@RequestBody WmsCartAddDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        cartService.add(userId, dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @Operation(summary = "更新购物车商品")
    @OperateType.Log(title = "更新购物车商品", operateType = OperateType.UPDATE, module = "wms", targetType = "cart")
    public R<?> update(@RequestBody WmsCartUpdateDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        cartService.update(userId, dto);
        return R.ok("更新成功");
    }

    @DeleteMapping("remove/{id}")
    @Operation(summary = "删除购物车商品")
    @OperateType.Log(title = "删除购物车商品", operateType = OperateType.DELETE, module = "wms", targetType = "cart")
    public R<?> remove(@PathVariable Serializable id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        cartService.remove(userId, id);
        return R.ok("删除成功");
    }

    @DeleteMapping("clear")
    @Operation(summary = "清空购物车")
    @OperateType.Log(title = "清空购物车", operateType = OperateType.DELETE, module = "wms", targetType = "cart")
    public R<?> clear() {
        Long userId = AuthContextHolder.getUser().getUserId();
        cartService.clear(userId);
        return R.ok("清空成功");
    }

    @GetMapping("count")
    @Operation(summary = "获取购物车商品数量")
    public R<Integer> count() {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(cartService.count(userId));
    }
}
