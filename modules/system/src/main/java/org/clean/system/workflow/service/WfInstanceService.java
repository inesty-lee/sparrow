package org.clean.system.workflow.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.workflow.dto.ApprovalDTO;
import org.clean.system.workflow.dto.InstanceQueryDTO;
import org.clean.system.workflow.dto.ResubmitDTO;
import org.clean.system.workflow.dto.StartApprovalDTO;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.vo.InstanceVO;

/**
 * 流程实例服务
 */
public interface WfInstanceService {

    /**
     * 发起审批
     * @return 实例ID
     */
    Long start(StartApprovalDTO dto);

    /**
     * 审批操作（通过/拒绝/回退/转交）
     */
    void approve(ApprovalDTO dto);

    /**
     * 撤回申请
     */
    void cancel(Long instanceId);

    /**
     * 获取实例详情（包含任务和审批记录）
     */
    InstanceVO getDetail(Long instanceId);

    /**
     * 根据业务标识和业务ID获取实例
     */
    InstanceVO getByBiz(String bizType, Long bizId);

    /**
     * 我发起的审批列表
     */
    Page<InstanceVO> getMyApplied(Page<WfInstance> page, InstanceQueryDTO query);

    /**
     * 待我审批的列表
     */
    Page<InstanceVO> getMyPending(Page<WfInstance> page, InstanceQueryDTO query);

    /**
     * 我已审批的列表
     */
    Page<InstanceVO> getMyApproved(Page<WfInstance> page, InstanceQueryDTO query);

    /**
     * 重新发起（审批被拒绝后）
     * @return 新实例ID
     */
    Long resubmit(ResubmitDTO dto);

    /**
     * 抄送给我的列表
     */
    Page<InstanceVO> getMyCc(Page<WfInstance> page, InstanceQueryDTO query);

    /**
     * 获取待我审批的数量
     */
    long getMyPendingCount();

    /**
     * 申请人催办：通知当前审批人尽快处理（限频 1 小时一次）
     */
    void urge(Long instanceId);

    /**
     * 超时自动处理（定时任务调用）：按实例流程定义快照中审批人节点的
     * 超时配置（termAuto/term/termMode），到期后执行自动通过或自动拒绝。
     * 未配置超时的任务直接返回。
     */
    void autoProcessOverdueTask(Long taskId);
}
