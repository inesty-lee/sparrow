package org.clean.system.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.workflow.dto.TemplateDTO;
import org.clean.system.workflow.entity.WfTemplate;
import org.clean.system.workflow.mapper.WfTemplateMapper;
import org.clean.system.workflow.service.OrgStructureService;
import org.clean.system.workflow.service.WfProcessEngine;
import org.clean.system.workflow.service.WfTemplateService;
import org.clean.system.workflow.vo.TemplateVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WfTemplateServiceImpl implements WfTemplateService {

    private final WfTemplateMapper templateMapper;
    private final WfProcessEngine processEngine;
    private final OrgStructureService orgStructureService;

    @Override
    public List<TemplateVO> list(Integer templateType) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTemplate::getState).eq(1)
                .orderBy(WfTemplate::getSort, true);
        if (templateType != null) {
            wrapper.and(WfTemplate::getTemplateType).eq(templateType);
        }
        List<WfTemplate> templates = templateMapper.selectListByQuery(wrapper);
        return templates.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<TemplateVO> page(Page<TemplateVO> page, String name) {
        QueryWrapper wrapper = QueryWrapper.create()
                .orderBy(WfTemplate::getSort, true);
        if (name != null && !name.isBlank()) {
            wrapper.and(WfTemplate::getName).like(name);
        }
        Page<WfTemplate> entityPage = templateMapper.paginate(
                Page.of(page.getPageNumber(), page.getPageSize()), wrapper);

        List<TemplateVO> voList = entityPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new Page<>(voList, page.getPageNumber(), page.getPageSize(), entityPage.getTotalRow());
    }

    @Override
    public TemplateVO getById(Long id) {
        WfTemplate template = templateMapper.selectOneById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        return toVO(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(TemplateDTO dto) {
        String processDefinition = dto.getProcessDefinition();
        if (processDefinition != null && !processDefinition.isBlank()) {
            processDefinition = processEngine.injectNodeIds(processDefinition);
        }

        if (dto.getId() == null) {
            WfTemplate template = new WfTemplate();
            template.setTenantId(TenantContextHolder.getTenantId());
            template.setName(dto.getName());
            template.setTemplateType(dto.getTemplateType() != null ? dto.getTemplateType() : 1);
            template.setBizType(dto.getBizType());
            template.setDescription(dto.getDescription());
            template.setFormSchema(dto.getFormSchema());
            template.setBizDisplaySchema(dto.getBizDisplaySchema());
            template.setSort(dto.getSort() != null ? dto.getSort() : 0);
            template.setState(1);
            template.setProcessDefinition(processDefinition);
            templateMapper.insert(template);
            log.info("新增流程模板：{}", template.getName());
        } else {
            WfTemplate template = templateMapper.selectOneById(dto.getId());
            if (template == null) {
                throw new BusinessException("模板不存在");
            }
            template.setName(dto.getName());
            template.setTemplateType(dto.getTemplateType());
            template.setBizType(dto.getBizType());
            template.setDescription(dto.getDescription());
            template.setFormSchema(dto.getFormSchema());
            template.setBizDisplaySchema(dto.getBizDisplaySchema());
            template.setSort(dto.getSort());
            template.setProcessDefinition(processDefinition);
            templateMapper.update(template);
            log.info("更新流程模板：{}", template.getName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WfTemplate template = templateMapper.selectOneById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        templateMapper.deleteById(id);
        log.info("删除流程模板：{}", template.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        WfTemplate template = templateMapper.selectOneById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        template.setState(state);
        templateMapper.update(template);
        log.info("更新流程模板状态：{} -> {}", template.getName(), state);
    }

    @Override
    public Map<String, List<Map<String, Object>>> resolveApprovers(Long templateId, Long applicantId) {
        WfTemplate template = templateMapper.selectOneById(templateId);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }

        if (applicantId == null) {

            applicantId = AuthContextHolder.getUser().getUserId();
        }

        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        if (template.getProcessDefinition() == null || template.getProcessDefinition().isBlank()) {
            return result;
        }

        JSONObject root = JSON.parseObject(template.getProcessDefinition());
        List<JSONObject> approverNodes = processEngine.findAllApproverNodes(root);

        for (JSONObject node : approverNodes) {
            String nodeId = node.getString("nodeId");
            int setType = node.getIntValue("setType");

            List<Map<String, Object>> approvers = new ArrayList<>();

            if (setType == 4) {
                Map<String, Object> info = new HashMap<>();
                info.put("userId", null);
                info.put("userName", null);
                info.put("setType", setType);
                info.put("typeName", "发起人自选");
                info.put("needSelect", true);
                approvers.add(info);
            } else {
                List<WfProcessEngine.AssigneeInfo> assignees = processEngine.resolveAssignees(node, applicantId);
                for (WfProcessEngine.AssigneeInfo a : assignees) {
                    Map<String, Object> info = new HashMap<>();
                    info.put("userId", a.userId());
                    info.put("userName", a.userName());
                    info.put("setType", setType);
                    info.put("typeName", getTypeName(setType));
                    info.put("needSelect", false);
                    approvers.add(info);
                }
                if (approvers.isEmpty() && setType != 4) {
                    Map<String, Object> info = new HashMap<>();
                    info.put("userId", null);
                    info.put("userName", null);
                    info.put("setType", setType);
                    info.put("typeName", getTypeName(setType));
                    info.put("needSelect", false);
                    info.put("unresolved", true);
                    approvers.add(info);
                }
            }

            result.put(nodeId, approvers);
        }

        return result;
    }

    private String getTypeName(int setType) {
        return switch (setType) {
            case 1 -> "指定成员";
            case 2 -> "主管";
            case 3 -> "角色";
            case 4 -> "发起人自选";
            case 5 -> "发起人自己";
            case 7 -> "连续多级主管";
            default -> "未知";
        };
    }

    private TemplateVO toVO(WfTemplate template) {
        TemplateVO vo = new TemplateVO();
        vo.setId(template.getId());
        vo.setName(template.getName());
        vo.setTemplateType(template.getTemplateType());
        vo.setTemplateTypeDesc(template.getTemplateType() != null && template.getTemplateType() == 2 ? "业务单据" : "在线表单");
        vo.setBizType(template.getBizType());
        vo.setDescription(template.getDescription());
        vo.setFormSchema(template.getFormSchema());
        vo.setBizDisplaySchema(template.getBizDisplaySchema());
        vo.setState(template.getState());
        vo.setSort(template.getSort());
        vo.setProcessDefinition(template.getProcessDefinition());
        vo.setCreateTime(template.getCreateTime());
        return vo;
    }
}
