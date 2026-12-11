package org.clean.wms.location.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.location.dto.WmsLocationSaveDTO;
import org.clean.wms.location.entity.WmsLocation;
import org.clean.wms.location.query.WmsLocationQuery;
import org.clean.wms.location.service.WmsLocationService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("wms/location")
@RequiredArgsConstructor
@Tag(name = "库位管理")
public class WmsLocationController {

    private final WmsLocationService locationService;

    @GetMapping("page")
    @Operation(summary = "库位-分页查询")
    public R<Page<WmsLocation>> page(Page<WmsLocation> page, WmsLocationQuery query) {
        return R.ok(locationService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "库位-列表查询")
    public R<List<WmsLocation>> list(WmsLocationQuery query) {
        return R.ok(locationService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "库位-详情")
    public R<WmsLocation> detail(@PathVariable Serializable id) {
        return R.ok(locationService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:location:add")
    @Operation(summary = "库位-新增")
    @OperateType.Log(title = "库位-新增", operateType = OperateType.INSERT, module = "wms", targetType = "location")
    public R<?> save(@RequestBody WmsLocationSaveDTO dto) {
        locationService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:location:edit")
    @Operation(summary = "库位-修改")
    @OperateType.Log(title = "库位-修改", operateType = OperateType.UPDATE, module = "wms", targetType = "location")
    public R<?> update(@RequestBody WmsLocationSaveDTO dto) {
        locationService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:location:delete")
    @Operation(summary = "库位-删除")
    @OperateType.Log(title = "库位-删除", operateType = OperateType.DELETE, module = "wms", targetType = "location")
    public R<?> delete(@PathVariable Serializable id) {
        locationService.delete(id);
        return R.ok("删除成功");
    }
}
