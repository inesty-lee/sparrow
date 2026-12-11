package org.clean.crm.customer.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.crm.customer.dto.CrmRecordSaveDTO;
import org.clean.crm.customer.service.CrmRecordService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("crm/record")
@RequiredArgsConstructor
@Tag(name = "CRM跟进记录管理")
public class CrmRecordController {

    private final CrmRecordService recordService;

    @GetMapping("list/{customerId}")
    @Operation(summary = "跟进记录-列表")
    public R<List<?>> list(@PathVariable Long customerId) {
        return R.ok(recordService.listByCustomerId(customerId));
    }

    @PostMapping("save")
    @SaCheckPermission("crm:record:save")
    @Operation(summary = "跟进记录-新增")
    @OperateType.Log(title = "跟进记录-新增", operateType = OperateType.INSERT, module = "crm", targetType = "record")
    public R<?> save(@RequestBody CrmRecordSaveDTO dto) {
        recordService.saveRecord(dto);
        return R.ok("添加成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("crm:record:delete")
    @Operation(summary = "跟进记录-删除")
    @OperateType.Log(title = "跟进记录-删除", operateType = OperateType.DELETE, module = "crm", targetType = "record")
    public R<?> delete(@PathVariable Serializable id) {
        recordService.deleteRecord(id);
        return R.ok("删除成功");
    }
}
