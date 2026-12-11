package org.clean.system.workflow.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.workflow.dto.ApprovalDTO;
import org.clean.system.workflow.dto.InstanceQueryDTO;
import org.clean.system.workflow.dto.ResubmitDTO;
import org.clean.system.workflow.dto.StartApprovalDTO;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.service.WfInstanceService;
import org.clean.system.workflow.vo.InstanceVO;
import org.springframework.web.bind.annotation.*;

/**
 * 流程实例管理
 */
@Tag(name = "流程实例管理")
@RestController
@RequestMapping("/wf/instance")
@RequiredArgsConstructor
public class WfInstanceController {

    private final WfInstanceService instanceService;

    @Operation(summary = "发起审批")
    @PostMapping("/start")
    @SaCheckPermission("system:wfInstance:start")
    @OperateType.Log(title = "发起审批", operateType = OperateType.INSERT, module = "system", targetType = "wfInstance")
    public R<Long> start(@Valid @RequestBody StartApprovalDTO dto) {
        return R.ok(instanceService.start(dto));
    }

    @Operation(summary = "审批操作")
    @PostMapping("/approve")
    @SaCheckPermission("system:wfInstance:approve")
    @OperateType.Log(title = "审批操作", operateType = OperateType.INSERT, module = "system", targetType = "wfInstance")
    public R<Void> approve(@Valid @RequestBody ApprovalDTO dto) {
        instanceService.approve(dto);
        return R.ok();
    }

    @Operation(summary = "撤回申请")
    @PostMapping("/cancel/{id}")
    @SaCheckPermission("system:wfInstance:cancel")
    @OperateType.Log(title = "撤回申请", operateType = OperateType.INSERT, module = "system", targetType = "wfInstance")
    public R<Void> cancel(@PathVariable Long id) {
        instanceService.cancel(id);
        return R.ok();
    }

    @Operation(summary = "申请人催办（限频 1 小时一次）")
    @PostMapping("/urge/{id}")
    @SaCheckPermission("system:wfInstance:urge")
    @OperateType.Log(title = "申请人催办（限频 1 小时一次）", operateType = OperateType.INSERT, module = "system", targetType = "wfInstance")
    public R<?> urge(@PathVariable Long id) {
        instanceService.urge(id);
        return R.ok("催办成功，已通知审批人");
    }

    @Operation(summary = "获取实例详情")
    @GetMapping("/{id}")
    public R<InstanceVO> getDetail(@PathVariable Long id) {
        return R.ok(instanceService.getDetail(id));
    }

    @Operation(summary = "根据业务类型和业务ID获取实例")
    @GetMapping("/biz")
    public R<InstanceVO> getByBiz(@RequestParam String bizType, @RequestParam Long bizId) {
        return R.ok(instanceService.getByBiz(bizType, bizId));
    }

    @Operation(summary = "我发起的审批")
    @GetMapping("/my-applied")
    public R<Page<InstanceVO>> getMyApplied(Page<WfInstance> page, InstanceQueryDTO query) {
        return R.ok(instanceService.getMyApplied(page, query));
    }

    @Operation(summary = "待我审批")
    @GetMapping("/my-pending")
    public R<Page<InstanceVO>> getMyPending(Page<WfInstance> page, InstanceQueryDTO query) {
        return R.ok(instanceService.getMyPending(page, query));
    }

    @Operation(summary = "我已审批")
    @GetMapping("/my-approved")
    public R<Page<InstanceVO>> getMyApproved(Page<WfInstance> page, InstanceQueryDTO query) {
        return R.ok(instanceService.getMyApproved(page, query));
    }

    @Operation(summary = "重新发起")
    @PostMapping("/resubmit")
    @SaCheckPermission("system:wfInstance:cancel")
    @OperateType.Log(title = "重新发起", operateType = OperateType.INSERT, module = "system", targetType = "wfInstance")
    public R<Long> resubmit(@Valid @RequestBody ResubmitDTO dto) {
        return R.ok(instanceService.resubmit(dto));
    }

    @Operation(summary = "抄送给我")
    @GetMapping("/my-cc")
    public R<Page<InstanceVO>> getMyCc(Page<WfInstance> page, InstanceQueryDTO query) {
        return R.ok(instanceService.getMyCc(page, query));
    }

    @Operation(summary = "待我审批数量")
    @GetMapping("/my-pending-count")
    public R<Long> getMyPendingCount() {
        return R.ok(instanceService.getMyPendingCount());
    }
}
