package org.clean.wms.outbound.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.wms.outbound.dto.WmsOtherOutboundSaveDTO;
import org.clean.wms.outbound.entity.WmsOtherOutbound;
import org.clean.wms.outbound.query.WmsOtherOutboundQuery;
import org.clean.wms.outbound.service.WmsOtherOutboundService;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

@RestController
@RequestMapping("wms/outbound")
@RequiredArgsConstructor
@Tag(name = "其他出库")
public class WmsOtherOutboundController {

    private final WmsOtherOutboundService outboundService;

    @GetMapping("page")
    @Operation(summary = "出库单-分页查询")
    public R<Page<WmsOtherOutbound>> page(Page<WmsOtherOutbound> page, WmsOtherOutboundQuery query) {
        return R.ok(outboundService.page(page, query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "出库单-详情")
    public R<?> detail(@PathVariable Serializable id) {
        return R.ok(outboundService.getDetailById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("wms:outbound:add")
    @Operation(summary = "出库单-新增")
    @OperateType.Log(title = "出库单-新增", operateType = OperateType.INSERT, module = "wms", targetType = "otherOutbound")
    public R<?> save(@RequestBody WmsOtherOutboundSaveDTO dto) {
        outboundService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("wms:outbound:edit")
    @Operation(summary = "出库单-更新")
    @OperateType.Log(title = "出库单-更新", operateType = OperateType.UPDATE, module = "wms", targetType = "otherOutbound")
    public R<?> update(@RequestBody WmsOtherOutboundSaveDTO dto) {
        outboundService.update(dto);
        return R.ok("更新成功");
    }

    @PostMapping("submit/{id}")
    @SaCheckPermission("wms:outbound:approve")
    @Operation(summary = "出库单-提交审批")
    @OperateType.Log(title = "出库单-提交审批", operateType = OperateType.UPDATE, module = "wms", targetType = "otherOutbound")
    public R<?> submit(@PathVariable Serializable id) {
        outboundService.submit(id);
        return R.ok("提交成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("wms:outbound:approve")
    @Operation(summary = "出库单-审批通过")
    @OperateType.Log(title = "出库单-审批通过", operateType = OperateType.UPDATE, module = "wms", targetType = "otherOutbound")
    public R<?> approve(@PathVariable Serializable id) {
        outboundService.approve(id);
        return R.ok("审批成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("wms:outbound:delete")
    @Operation(summary = "出库单-删除")
    @OperateType.Log(title = "出库单-删除", operateType = OperateType.DELETE, module = "wms", targetType = "otherOutbound")
    public R<?> delete(@PathVariable Serializable id) {
        outboundService.delete(id);
        return R.ok("删除成功");
    }
}
