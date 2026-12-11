package org.clean.mes.finished.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.mes.finished.dto.MesFinishedSaveDTO;
import org.clean.mes.finished.entity.MesFinishedRecord;
import org.clean.mes.finished.query.MesFinishedQuery;
import org.clean.mes.finished.service.MesFinishedService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mes/finished")
@RequiredArgsConstructor
@Tag(name = "MES成品入库管理")
public class MesFinishedController {

    private final MesFinishedService finishedService;

    @GetMapping("page")
    @Operation(summary = "成品入库-分页查询")
    public R<Page<MesFinishedRecord>> page(Page<MesFinishedRecord> page, MesFinishedQuery query) {
        return R.ok(finishedService.page(page, query));
    }

    @GetMapping("list")
    @Operation(summary = "成品入库-列表查询")
    public R<List<MesFinishedRecord>> list(MesFinishedQuery query) {
        return R.ok(finishedService.list(query));
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "成品入库-详情")
    public R<MesFinishedRecord> detail(@PathVariable Serializable id) {
        return R.ok(finishedService.getById(id));
    }

    @PostMapping("save")
    @SaCheckPermission("mes:finished:save")
    @Operation(summary = "成品入库-保存")
    @OperateType.Log(title = "成品入库-保存", operateType = OperateType.INSERT, module = "mes", targetType = "finished")
    public R<?> save(@RequestBody MesFinishedSaveDTO dto) {
        finishedService.save(dto);
        return R.ok("添加成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("mes:finished:delete")
    @Operation(summary = "成品入库-删除")
    @OperateType.Log(title = "成品入库-删除", operateType = OperateType.DELETE, module = "mes", targetType = "finished")
    public R<?> delete(@PathVariable Serializable id) {
        finishedService.delete(id);
        return R.ok("删除成功");
    }

    @GetMapping("statistics")
    @Operation(summary = "成品入库-统计")
    public R<Map<String, Object>> statistics() {
        return R.ok(finishedService.getStatistics());
    }
}
