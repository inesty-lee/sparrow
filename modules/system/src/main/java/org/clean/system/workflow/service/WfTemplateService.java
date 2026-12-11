package org.clean.system.workflow.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.workflow.dto.TemplateDTO;
import org.clean.system.workflow.vo.TemplateVO;

import java.util.List;
import java.util.Map;

/**
 * 流程模板服务
 */
public interface WfTemplateService {

    /**
     * 获取模板列表
     * @param templateType 模板类型（可选，1-业务，2-系统）
     */
    List<TemplateVO> list(Integer templateType);

    /**
     * 分页查询模板
     */
    Page<TemplateVO> page(Page<TemplateVO> page, String name);

    /**
     * 获取模板详情
     */
    TemplateVO getById(Long id);

    /**
     * 保存模板（新增或更新）
     */
    void save(TemplateDTO dto);

    /**
     * 删除模板
     */
    void delete(Long id);

    /**
     * 启用/禁用模板
     */
    void updateState(Long id, Integer state);

    /**
     * 解析流程节点审批人
     * @param templateId 模板ID
     * @param applicantId 申请人ID（用于解析主管等）
     * @return Map<nodeId, List<{userId, userName, setType, typeName}>>
     */
    Map<String, List<Map<String, Object>>> resolveApprovers(Long templateId, Long applicantId);
}
