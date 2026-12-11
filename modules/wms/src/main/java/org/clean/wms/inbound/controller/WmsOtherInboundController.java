package org.clean.wms.inbound.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.inbound.dto.WmsOtherInboundSaveDTO;
import org.clean.wms.inbound.entity.WmsOtherInbound;
import org.clean.wms.inbound.query.WmsOtherInboundQuery;
import org.clean.wms.inbound.service.WmsOtherInboundService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

@RestController
@RequestMapping("wms/inbound")
@RequiredArgsConstructor
@Tag(name = "其他入库")
public class WmsOtherInboundController {

    private final WmsOtherInboundService inboundService;

    @GetMapping("page")
    @Operation(summary = "入库单-分页查询")
    public R<Page<WmsOtherInbound>> page(Page<WmsOtherInbound> page, WmsOtherInboundQuery query) {
        return R.ok(inboundService.page(page, query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "入库单-详情")
    public R<?> detail(@PathVariable Serializable id) {
        return R.ok(inboundService.getDetailById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:inbound:add")
    @Operation(summary = "入库单-新增")
    @OperateType.Log(title = "入库单-新增", operateType = OperateType.INSERT, module = "wms", targetType = "otherInbound")
    public R<?> save(@RequestBody WmsOtherInboundSaveDTO dto) {
        inboundService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:inbound:edit")
    @Operation(summary = "入库单-更新")
    @OperateType.Log(title = "入库单-更新", operateType = OperateType.UPDATE, module = "wms", targetType = "otherInbound")
    public R<?> update(@RequestBody WmsOtherInboundSaveDTO dto) {
        inboundService.update(dto);
        return R.ok("更新成功");
    }

    @PostMapping("submit/{id}")
    @SaCheckPermission("wms:inbound:approve")
    @Operation(summary = "入库单-提交审批")
    @OperateType.Log(title = "入库单-提交审批", operateType = OperateType.UPDATE, module = "wms", targetType = "otherInbound")
    public R<?> submit(@PathVariable Serializable id) {
        inboundService.submit(id);
        return R.ok("提交成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("wms:inbound:approve")
    @Operation(summary = "入库单-审批通过")
    @OperateType.Log(title = "入库单-审批通过", operateType = OperateType.UPDATE, module = "wms", targetType = "otherInbound")
    public R<?> approve(@PathVariable Serializable id) {
        inboundService.approve(id);
        return R.ok("审批成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:inbound:delete")
    @Operation(summary = "入库单-删除")
    @OperateType.Log(title = "入库单-删除", operateType = OperateType.DELETE, module = "wms", targetType = "otherInbound")
    public R<?> delete(@PathVariable Serializable id) {
        inboundService.delete(id);
        return R.ok("删除成功");
    }
}
