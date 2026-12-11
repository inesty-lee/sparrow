package org.clean.system.workflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.workflow.spi.WorkflowBizFieldGroup;
import org.clean.system.workflow.service.WorkflowBizFieldService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 业务审批字段目录（供"流程模板 - 配置字段"按业务模块拉取真实字段）。
 */
@Tag(name = "业务审批字段目录")
@RestController
@RequestMapping("/wf/biz-field")
@RequiredArgsConstructor
public class WfBizFieldController {

    private final WorkflowBizFieldService bizFieldService;

    @Operation(summary = "可用业务模块列表（配置字段时供业务人员选择，如：合同）")
    @GetMapping("/modules")
    public R<List<Map<String, String>>> modules() {
        return R.ok(bizFieldService.modules());
    }

    @Operation(summary = "获取某业务模块可配置展示的字段目录（配置字段页选择模块后拉取）")
    @GetMapping("/catalog")
    public R<List<WorkflowBizFieldGroup>> catalog(@RequestParam String module) {
        return R.ok(bizFieldService.catalog(module));
    }

    @Operation(summary = "加载某业务主键的真实业务快照（发起页传模板ID，按模板绑定模块解析；详情页也可直接传业务标识）")
    @GetMapping("/snapshot")
    public R<Map<String, Object>> snapshot(@RequestParam(required = false) Long templateId,
                                           @RequestParam(required = false) String bizType,
                                           @RequestParam String bizId) {
        return R.ok(bizFieldService.snapshot(templateId, bizType, bizId));
    }
}
