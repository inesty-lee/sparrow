package org.clean.wms.address.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.wms.address.dto.WmsAddressSaveDTO;
import org.clean.wms.address.entity.WmsAddress;
import org.clean.wms.address.service.WmsAddressService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("wms/address")
@RequiredArgsConstructor
@Tag(name = "收货地址管理")
public class WmsAddressController {

    private final WmsAddressService addressService;

    @GetMapping("list")
    @Operation(summary = "地址列表")
    public R<List<WmsAddress>> list() {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(addressService.list(userId));
    }

    @GetMapping("default")
    @Operation(summary = "获取默认地址")
    public R<WmsAddress> getDefault() {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(addressService.getDefault(userId));
    }

    @GetMapping("{id}")
    @Operation(summary = "地址详情")
    public R<WmsAddress> getById(@PathVariable Long id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(addressService.getById(userId, id));
    }

    @PostMapping("save")
    @Operation(summary = "保存地址")
    @OperateType.Log(title = "保存地址", operateType = OperateType.INSERT, module = "wms", targetType = "address")
    public R<?> save(@RequestBody WmsAddressSaveDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        addressService.save(userId, dto);
        return R.ok("保存成功");
    }

    @DeleteMapping("{id}")
    @Operation(summary = "删除地址")
    @OperateType.Log(title = "删除地址", operateType = OperateType.DELETE, module = "wms", targetType = "address")
    public R<?> remove(@PathVariable Long id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        addressService.remove(userId, id);
        return R.ok("删除成功");
    }

    @PostMapping("default/{id}")
    @Operation(summary = "设为默认")
    @OperateType.Log(title = "设为默认", operateType = OperateType.UPDATE, module = "wms", targetType = "address")
    public R<?> setDefault(@PathVariable Long id) {
        Long userId = AuthContextHolder.getUser().getUserId();
        addressService.setDefault(userId, id);
        return R.ok("设置成功");
    }
}
