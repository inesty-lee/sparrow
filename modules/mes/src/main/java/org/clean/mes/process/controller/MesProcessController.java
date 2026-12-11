package org.clean.mes.process.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.process.dto.MesProcessSaveDTO;
import org.clean.mes.process.entity.MesProcess;
import org.clean.mes.process.query.MesProcessQuery;
import org.clean.mes.process.service.MesProcessService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping("/mes/process")
@RequiredArgsConstructor
@Tag(name = "MES工序管理")
public class MesProcessController {

    private final MesProcessService processService;

    @GetMapping("page")
    @Operation(summary = "工序-分页查询")
    public R<Page<MesProcess>> page(Page<MesProcess> page, MesProcessQuery query) {
        return R.ok(processService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "工序-列表查询")
    public R<List<MesProcess>> list(MesProcessQuery query) {
        return R.ok(processService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "工序-详情")
    public R<MesProcess> detail(@PathVariable Serializable id) {
        return R.ok(processService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("mes:process:add")
    @Operation(summary = "工序-新增")
    @OperateType.Log(title = "工序-新增", operateType = OperateType.INSERT, module = "mes", targetType = "process")
    public R<?> save(@RequestBody MesProcessSaveDTO dto) {
        processService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("mes:process:update")
    @Operation(summary = "工序-修改")
    @OperateType.Log(title = "工序-修改", operateType = OperateType.UPDATE, module = "mes", targetType = "process")
    public R<?> update(@RequestBody MesProcessSaveDTO dto) {
        processService.update(dto);
        return R.ok("修改成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:process:delete")
    @Operation(summary = "工序-删除")
    @OperateType.Log(title = "工序-删除", operateType = OperateType.DELETE, module = "mes", targetType = "process")
    public R<?> delete(@PathVariable Serializable id) {
        processService.delete(id);
        return R.ok("删除成功");
    }
}
