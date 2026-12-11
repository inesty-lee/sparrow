package org.clean.system.workflow.service;

import org.clean.common.workflow.spi.WorkflowBizFieldGroup;

import java.util.List;
import java.util.Map;

/**
 * 业务审批字段目录服务：按业务模块标识分发给已接入的字段目录提供者。
 */
public interface WorkflowBizFieldService {

    /**
     * 可用业务模块列表（配置字段时由业务人员下拉选择），如 [{value:'contract', name:'合同'}]。
     */
    List<Map<String, String>> modules();

    /**
     * 获取某业务模块可配置展示的字段目录；未接入提供者时返回空列表。
     *
     * @param module 业务模块标识（如 contract），由配置字段页下拉选择后显式传入
     */
    List<WorkflowBizFieldGroup> catalog(String module);

    /**
     * 按业务主键加载真实业务快照，提供两个通道（任选其一即可）：
     * 1) 发起流程页：传 templateId，后端按模板绑定的业务模块（template.bizType）解析；
     * 2) 审批详情/进度页：只有实例记录的 bizType，直接传 bizType 解析。
     * 未匹配到提供者或 bizId 为空时返回空 Map。
     *
     * @param templateId 流程模板ID（可选，二选一）
     * @param bizType    业务模块标识（可选，二选一，如 contract）
     * @param bizId      业务主键
     */
    Map<String, Object> snapshot(Long templateId, String bizType, String bizId);
}
