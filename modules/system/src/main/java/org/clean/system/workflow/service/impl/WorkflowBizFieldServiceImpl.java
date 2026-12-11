package org.clean.system.workflow.service.impl;

import lombok.RequiredArgsConstructor;
import org.clean.common.workflow.spi.WorkflowBizFieldGroup;
import org.clean.common.workflow.spi.WorkflowBizFieldProvider;
import org.clean.system.workflow.entity.WfTemplate;
import org.clean.system.workflow.mapper.WfTemplateMapper;
import org.clean.system.workflow.service.WorkflowBizFieldService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按业务模块分发到各业务模块（hro 等）注册的字段目录提供者。
 *
 * <p>业务模块标识与模板绑定：模块发起模板在"配置字段"时选择业务模块并保存到模板 bizType；
 * 发起流程页只需传模板ID，后端按模板绑定的业务模块分发，前端无需感知业务模块标识。
 */
@Service
@RequiredArgsConstructor
public class WorkflowBizFieldServiceImpl implements WorkflowBizFieldService {

    private final List<WorkflowBizFieldProvider> bizFieldProviders;
    private final WfTemplateMapper templateMapper;

    private WorkflowBizFieldProvider resolve(String bizType) {
        if (bizType == null) {
            return null;
        }
        for (WorkflowBizFieldProvider provider : bizFieldProviders) {
            if (bizType.equals(provider.bizType())) {
                return provider;
            }
        }
        return null;
    }

    @Override
    public List<Map<String, String>> modules() {
        List<Map<String, String>> modules = new ArrayList<>();
        for (WorkflowBizFieldProvider provider : bizFieldProviders) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("value", provider.bizType());
            item.put("name", provider.moduleName());
            modules.add(item);
        }
        return modules;
    }

    @Override
    public List<WorkflowBizFieldGroup> catalog(String module) {
        WorkflowBizFieldProvider provider = resolve(module);
        return provider == null ? Collections.emptyList() : provider.catalog();
    }

    @Override
    public Map<String, Object> snapshot(Long templateId, String bizType, String bizId) {
        if (bizId == null) {
            return Collections.emptyMap();
        }
        // 优先用显式传入的业务模块标识（审批详情/进度页只有实例 bizType 的场景）；
        // 否则回查模板绑定的业务模块（发起流程页只传 templateId 的场景）
        String type = (bizType != null && !bizType.isBlank()) ? bizType : null;
        if (type == null && templateId != null) {
            WfTemplate template = templateMapper.selectOneById(templateId);
            if (template != null && template.getBizType() != null && !template.getBizType().isBlank()) {
                type = template.getBizType();
            }
        }
        if (type == null) {
            return Collections.emptyMap();
        }
        WorkflowBizFieldProvider provider = resolve(type);
        if (provider == null) {
            return Collections.emptyMap();
        }
        Map<String, Object> snapshot = provider.loadBizSnapshot(bizId);
        return snapshot == null ? Collections.emptyMap() : snapshot;
    }
}
