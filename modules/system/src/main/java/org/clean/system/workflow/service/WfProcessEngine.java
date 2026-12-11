package org.clean.system.workflow.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.userRole.entity.SysUserRole;
import org.clean.system.userRole.mapper.SysUserRoleMapper;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.entity.WfTask;
import org.clean.system.workflow.entity.WfTaskAssignee;
import org.clean.system.workflow.enums.*;
import org.clean.system.workflow.mapper.WfTaskAssigneeMapper;
import org.clean.system.workflow.mapper.WfTaskMapper;
import org.clean.system.message.service.SysMessageService;
import org.springframework.stereotype.Component;

import java.util.*;

import org.clean.system.workflow.dto.StartApprovalDTO;

/**
 * 审批流核心引擎
 * 负责：JSON树解析、节点推进、条件评估、审批人解析、任务创建
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WfProcessEngine {

    private final WfTaskMapper taskMapper;
    private final WfTaskAssigneeMapper assigneeMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final OrgStructureService orgStructureService;
    private final SysMessageService messageService;

    // ==================== JSON 树操作 ====================

    /**
     * 为 JSON 树中的每个节点注入 nodeId（如果没有的话）
     */
    public String injectNodeIds(String processDefinitionJson) {
        JSONObject root = JSON.parseObject(processDefinitionJson);
        injectNodeIdRecursive(root);
        return root.toJSONString();
    }

    private void injectNodeIdRecursive(JSONObject node) {
        if (node == null) return;

        // 注入 nodeId
        if (!node.containsKey("nodeId") || node.getString("nodeId") == null || node.getString("nodeId").isBlank()) {
            node.put("nodeId", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        }

        // 递归处理 childNode
        if (node.containsKey("childNode") && node.get("childNode") instanceof JSONObject) {
            injectNodeIdRecursive(node.getJSONObject("childNode"));
        }

        // 递归处理条件分支
        if (node.containsKey("conditionNodes") && node.get("conditionNodes") instanceof JSONArray) {
            JSONArray conditions = node.getJSONArray("conditionNodes");
            for (int i = 0; i < conditions.size(); i++) {
                JSONObject condition = conditions.getJSONObject(i);
                injectNodeIdRecursive(condition);
                // 条件分支内的 childNode
                if (condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject) {
                    injectNodeIdRecursive(condition.getJSONObject("childNode"));
                }
            }
        }
    }

    /**
     * 根据 nodeId 在 JSON 树中查找节点
     */
    public JSONObject findNodeById(JSONObject root, String nodeId) {
        if (root == null) return null;
        if (nodeId.equals(root.getString("nodeId"))) return root;

        // 查找 childNode
        if (root.containsKey("childNode") && root.get("childNode") instanceof JSONObject) {
            JSONObject found = findNodeById(root.getJSONObject("childNode"), nodeId);
            if (found != null) return found;
        }

        // 查找条件分支
        if (root.containsKey("conditionNodes") && root.get("conditionNodes") instanceof JSONArray) {
            JSONArray conditions = root.getJSONArray("conditionNodes");
            for (int i = 0; i < conditions.size(); i++) {
                JSONObject condition = conditions.getJSONObject(i);
                JSONObject found = findNodeById(condition, nodeId);
                if (found != null) return found;
                if (condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject) {
                    found = findNodeById(condition.getJSONObject("childNode"), nodeId);
                    if (found != null) return found;
                }
            }
        }
        return null;
    }

    /**
     * 从流程定义中找出所有审批节点（type=1）
     */
    public List<JSONObject> findAllApproverNodes(JSONObject root) {
        List<JSONObject> result = new ArrayList<>();
        collectApproverNodes(root, result);
        return result;
    }

    public List<JSONObject> findExecutedPathNodes(JSONObject root, Map<String, Object> formData) {
        List<JSONObject> result = new ArrayList<>();
        collectExecutedPathNodes(root, formData, result);
        return result;
    }

    private void collectExecutedPathNodes(JSONObject node, Map<String, Object> formData, List<JSONObject> result) {
        if (node == null) return;

        int type = node.getIntValue("type");
        if (type == NodeType.APPROVER || type == NodeType.SEND) {
            result.add(node);
        }

        if (type == NodeType.BRANCH) {
            JSONArray conditionNodes = node.getJSONArray("conditionNodes");
            if (conditionNodes != null && !conditionNodes.isEmpty()) {
                List<JSONObject> conditions = new ArrayList<>();
                for (int i = 0; i < conditionNodes.size(); i++) {
                    conditions.add(conditionNodes.getJSONObject(i));
                }
                conditions.sort(Comparator.comparingInt(c -> c.getIntValue("priorityLevel")));

                JSONObject matchedCondition = null;
                for (JSONObject condition : conditions) {
                    JSONArray conditionList = condition.getJSONArray("conditionList");
                    if (conditionList == null || conditionList.isEmpty()) {
                        matchedCondition = condition;
                        break;
                    }
                    int conditionMode = condition.getIntValue("conditionMode");
                    boolean matched = evaluateConditions(conditionList, conditionMode, formData);
                    if (matched) {
                        matchedCondition = condition;
                        break;
                    }
                }
                if (matchedCondition == null) {
                    matchedCondition = conditions.get(conditions.size() - 1);
                }

                if (matchedCondition.containsKey("childNode") && matchedCondition.get("childNode") instanceof JSONObject) {
                    collectExecutedPathNodes(matchedCondition.getJSONObject("childNode"), formData, result);
                }
            }
            if (node.containsKey("childNode") && node.get("childNode") instanceof JSONObject) {
                collectExecutedPathNodes(node.getJSONObject("childNode"), formData, result);
            }
            return;
        }

        if (node.containsKey("childNode") && node.get("childNode") instanceof JSONObject) {
            collectExecutedPathNodes(node.getJSONObject("childNode"), formData, result);
        }
    }

    private void collectApproverNodes(JSONObject node, List<JSONObject> result) {
        if (node == null) return;

        int type = node.getIntValue("type");
        if (type == NodeType.APPROVER) {
            result.add(node);
        }

        // 递归处理 childNode
        if (node.containsKey("childNode") && node.get("childNode") instanceof JSONObject) {
            collectApproverNodes(node.getJSONObject("childNode"), result);
        }

        // 递归处理条件分支
        if (node.containsKey("conditionNodes") && node.get("conditionNodes") instanceof JSONArray) {
            JSONArray conditions = node.getJSONArray("conditionNodes");
            for (int i = 0; i < conditions.size(); i++) {
                JSONObject condition = conditions.getJSONObject(i);
                collectApproverNodes(condition, result);
                // 条件分支内的 childNode
                if (condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject) {
                    collectApproverNodes(condition.getJSONObject("childNode"), result);
                }
            }
        }
    }

    /**
     * 获取 JSON 树中第一个可执行节点（跳过发起人节点）
     * 返回的是第一个 type=1(审批) 或 type=2(抄送) 或 type=4(分支) 的节点
     */
    public JSONObject findFirstActionableNode(JSONObject root) {
        if (root == null) return null;
        int type = root.getIntValue("type");
        if (type == NodeType.APPROVER || type == NodeType.SEND) {
            return root;
        }
        if (type == NodeType.BRANCH) {
            return root; // 分支节点需要评估条件
        }
        // type=0 (promoter) 或 type=3 (condition) → 跳到 childNode
        if (root.containsKey("childNode") && root.get("childNode") instanceof JSONObject) {
            return findFirstActionableNode(root.getJSONObject("childNode"));
        }
        return null;
    }

    /**
     * 找到指定节点的下一个可执行节点
     * 此方法需要知道当前节点在树中的 "后继" — 即 childNode
     */
    public JSONObject findNextNode(JSONObject currentNode) {
        if (currentNode == null) return null;
        if (currentNode.containsKey("childNode") && currentNode.get("childNode") instanceof JSONObject) {
            JSONObject child = currentNode.getJSONObject("childNode");
            int childType = child.getIntValue("type");
            if (childType == NodeType.APPROVER || childType == NodeType.SEND) {
                return child;
            }
            if (childType == NodeType.BRANCH) {
                return child; // 返回分支节点，调用方需要评估条件
            }
            // 如果是其他类型，继续往下找
            return findNextNode(child);
        }
        return null; // 没有后续节点 → 流程结束
    }

    // ==================== 条件分支评估 ====================

    /**
     * 评估分支节点（type=4），返回匹配的条件分支中的第一个可执行节点
     * @param branchNode type=4 的分支容器节点
     * @param formData   业务表单数据
     * @return 匹配分支的第一个可执行节点，如果分支内没有节点则返回分支容器的 childNode
     */
    public JSONObject evaluateBranch(JSONObject branchNode, Map<String, Object> formData) {
        JSONArray conditionNodes = branchNode.getJSONArray("conditionNodes");
        if (conditionNodes == null || conditionNodes.isEmpty()) {
            log.info("条件分支无conditionNodes，走childNode");
            return findNextNode(branchNode);
        }

        log.info("评估条件分支: conditionNodes数量={}, formData={}", conditionNodes.size(), formData);

        List<JSONObject> conditions = new ArrayList<>();
        for (int i = 0; i < conditionNodes.size(); i++) {
            conditions.add(conditionNodes.getJSONObject(i));
        }
        conditions.sort(Comparator.comparingInt(c -> c.getIntValue("priorityLevel")));

        for (JSONObject condition : conditions) {
            String nodeName = condition.getString("nodeName");
            JSONArray conditionList = condition.getJSONArray("conditionList");
            
            log.info("评估条件分支[{}]: nodeName={}, conditionList={}", 
                    condition.getIntValue("priorityLevel"), nodeName, conditionList);
            
            if (conditionList == null || conditionList.isEmpty()) {
                log.info("条件分支[{}]无条件，作为默认分支", nodeName);
                return resolveConditionBranch(condition, branchNode);
            }

            int conditionMode = condition.getIntValue("conditionMode");
            boolean matched = evaluateConditions(conditionList, conditionMode, formData);
            log.info("条件分支[{}]评估结果: {}", nodeName, matched);
            
            if (matched) {
                return resolveConditionBranch(condition, branchNode);
            }
        }

        log.info("所有条件都不匹配，走最后一个分支作为默认");
        JSONObject lastCondition = conditions.get(conditions.size() - 1);
        return resolveConditionBranch(lastCondition, branchNode);
    }

    private JSONObject resolveConditionBranch(JSONObject condition, JSONObject branchNode) {
        String nodeName = condition.getString("nodeName");
        log.info("resolveConditionBranch: condition={}, hasChildNode={}, branchChildType={}", 
                nodeName, 
                condition.containsKey("childNode"),
                condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject 
                    ? condition.getJSONObject("childNode").getIntValue("type") : "null");
        
        if (condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject) {
            JSONObject branchChild = condition.getJSONObject("childNode");
            int childType = branchChild.getIntValue("type");
            if (childType == NodeType.APPROVER || childType == NodeType.SEND) {
                log.info("返回分支[{}]的直接子节点: type={}, nodeName={}", nodeName, childType, branchChild.getString("nodeName"));
                return branchChild;
            }
            if (childType == NodeType.BRANCH) {
                log.info("返回分支[{}]的嵌套分支节点", nodeName);
                return branchChild;
            }
            log.info("返回分支[{}]的第一个可执行节点", nodeName);
            return findFirstActionableNode(branchChild);
        }
        log.info("分支[{}]内无节点，走分支容器的childNode", nodeName);
        return findNextNode(branchNode);
    }

    private boolean evaluateConditions(JSONArray conditionList, int conditionMode, Map<String, Object> formData) {
        if (formData == null) formData = Collections.emptyMap();

        for (int i = 0; i < conditionList.size(); i++) {
            JSONObject cond = conditionList.getJSONObject(i);
            String field = cond.getString("field");
            String operator = cond.getString("operator");
            String expectValue = cond.getString("value");
            Object actualValue = formData.get(field);

            boolean result = evaluateSingle(actualValue, operator, expectValue);
            log.info("条件评估: field={}, actualValue={}, operator={}, expectValue={}, result={}", 
                    field, actualValue, operator, expectValue, result);

            if (conditionMode == 2 && result) return true;   // 或：有一个满足即可
            if (conditionMode == 1 && !result) return false;  // 且：有一个不满足即失败
        }

        return conditionMode == 1; // 且：全部满足返回true; 或：全不满足返回false
    }

    private boolean evaluateSingle(Object actualValue, String operator, String expectValue) {
        if (actualValue == null) return false;
        String actual = actualValue.toString();

        try {
            return switch (operator) {
                case "=" -> actual.equals(expectValue);
                case "!=" -> !actual.equals(expectValue);
                case ">" -> Double.parseDouble(actual) > Double.parseDouble(expectValue);
                case ">=" -> Double.parseDouble(actual) >= Double.parseDouble(expectValue);
                case "<" -> Double.parseDouble(actual) < Double.parseDouble(expectValue);
                case "<=" -> Double.parseDouble(actual) <= Double.parseDouble(expectValue);
                case "include" -> actual.contains(expectValue);
                case "notinclude" -> !actual.contains(expectValue);
                default -> false;
            };
        } catch (NumberFormatException e) {
            // 数值比较失败时退化为字符串比较
            return actual.equals(expectValue);
        }
    }

    // ==================== 审批人解析 & 任务创建 ====================

    /**
     * 推进流程到下一个节点并创建任务
     * @param instance     流程实例
     * @param currentNode  当前完成的节点（JSON节点）
     * @param formData     表单数据
     * @return true=流程继续, false=流程结束
     */
    public boolean advanceToNext(WfInstance instance, JSONObject currentNode, Map<String, Object> formData) {
        return advanceToNext(instance, currentNode, formData, Collections.emptyMap());
    }

    public boolean advanceToNext(WfInstance instance, JSONObject currentNode, Map<String, Object> formData, 
                                 Map<String, List<Long>> selectedApprovers) {
        String nodeId = currentNode.getString("nodeId");
        log.info("advanceToNext: 当前节点nodeId={}, nodeName={}", nodeId, currentNode.getString("nodeName"));
        
        JSONObject root = JSON.parseObject(instance.getProcessDefinition());
        JSONObject nextNode = findNextNodeFromRoot(root, nodeId);
        
        log.info("advanceToNext: 下一个节点={}", nextNode != null ? 
                "nodeId=" + nextNode.getString("nodeId") + ", type=" + nextNode.getIntValue("type") : "null");
        
        return activateNode(instance, nextNode, formData, selectedApprovers);
    }

    public JSONObject findNextNodeFromRoot(JSONObject root, String currentNodeId) {
        JSONObject currentNode = findNodeById(root, currentNodeId);
        if (currentNode == null) return null;
        
        if (currentNode.containsKey("childNode") && currentNode.get("childNode") instanceof JSONObject) {
            JSONObject child = currentNode.getJSONObject("childNode");
            int childType = child.getIntValue("type");
            if (childType == NodeType.APPROVER || childType == NodeType.SEND || childType == NodeType.BRANCH) {
                return child;
            }
            return findNextNode(child);
        }
        
        return findNextNodeFromParent(root, currentNodeId);
    }

    private JSONObject findNextNodeFromParent(JSONObject root, String nodeId) {
        return findNextNodeFromParentRecursive(root, nodeId, null, null);
    }

    private JSONObject findNextNodeFromParentRecursive(JSONObject node, String targetNodeId, JSONObject parentBranchNode, JSONObject parentConditionNode) {
        if (node == null) return null;
        
        String nodeId = node.getString("nodeId");
        if (nodeId != null && nodeId.equals(targetNodeId)) {
            if (parentConditionNode != null && parentBranchNode != null) {
                if (parentBranchNode.containsKey("childNode") && parentBranchNode.get("childNode") instanceof JSONObject) {
                    JSONObject branchChild = parentBranchNode.getJSONObject("childNode");
                    int childType = branchChild.getIntValue("type");
                    if (childType == NodeType.APPROVER || childType == NodeType.SEND || childType == NodeType.BRANCH) {
                        return branchChild;
                    }
                    return findNextNode(branchChild);
                }
            }
        }
        
        if (node.containsKey("childNode") && node.get("childNode") instanceof JSONObject) {
            JSONObject result = findNextNodeFromParentRecursive(node.getJSONObject("childNode"), targetNodeId, node, parentConditionNode);
            if (result != null) return result;
        }
        
        if (node.containsKey("conditionNodes") && node.get("conditionNodes") instanceof JSONArray) {
            JSONArray conditions = node.getJSONArray("conditionNodes");
            for (int i = 0; i < conditions.size(); i++) {
                JSONObject condition = conditions.getJSONObject(i);
                if (condition.containsKey("childNode") && condition.get("childNode") instanceof JSONObject) {
                    JSONObject result = findNextNodeFromParentRecursive(condition.getJSONObject("childNode"), targetNodeId, node, condition);
                    if (result != null) return result;
                }
            }
        }
        
        return null;
    }

    /**
     * 激活一个节点（创建任务、处理分支）
     * @return true=流程继续, false=流程结束
     */
    public boolean activateNode(WfInstance instance, JSONObject node, Map<String, Object> formData) {
        return activateNode(instance, node, formData, Collections.emptyMap());
    }

    public boolean activateNode(WfInstance instance, JSONObject node, Map<String, Object> formData,
                                Map<String, List<Long>> selectedApprovers) {
        if (node == null) {
            log.info("activateNode: node is null, return false");
            return false;
        }

        int type = node.getIntValue("type");
        log.info("activateNode: nodeId={}, nodeName={}, type={}", 
                node.getString("nodeId"), node.getString("nodeName"), type);

        if (type == NodeType.BRANCH) {
            log.info("进入分支节点处理");
            JSONObject matchedNode = evaluateBranch(node, formData);
            return activateNode(instance, matchedNode, formData, selectedApprovers);
        }

        if (type == NodeType.APPROVER) {
            createApproverTask(instance, node, selectedApprovers);
            return true;
        }

        if (type == NodeType.SEND) {
            createSendTask(instance, node);
            return advanceToNext(instance, node, formData, selectedApprovers);
        }

        JSONObject next = findNextNode(node);
        log.info("查找下一个节点: {}", next != null ? 
                "type=" + next.getIntValue("type") + ", nodeName=" + next.getString("nodeName") : "null");
        return activateNode(instance, next, formData, selectedApprovers);
    }

    /**
     * 创建审批任务
     */
    private void createApproverTask(WfInstance instance, JSONObject node, Map<String, List<Long>> selectedApprovers) {
        String nodeId = node.getString("nodeId");
        
        QueryWrapper oldTaskWrapper = QueryWrapper.create()
                .where(WfTask::getInstanceId).eq(instance.getId())
                .and(WfTask::getNodeId).eq(nodeId)
                .and(WfTask::getStatus).eq(TaskStatus.REJECTED);
        List<WfTask> oldTasks = taskMapper.selectListByQuery(oldTaskWrapper);
        for (WfTask oldTask : oldTasks) {
            QueryWrapper deleteAssigneeWrapper = QueryWrapper.create()
                    .where(WfTaskAssignee::getTaskId).eq(oldTask.getId());
            assigneeMapper.deleteByQuery(deleteAssigneeWrapper);
            taskMapper.deleteById(oldTask.getId());
        }

        WfTask task = new WfTask();
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setInstanceId(instance.getId());
        task.setNodeId(nodeId);
        task.setNodeName(node.getString("nodeName"));
        task.setNodeType(NodeType.APPROVER);
        task.setStatus(TaskStatus.PENDING);

        int setType = node.getIntValue("setType");
        task.setSetType(SetType.fromCode(setType));

        int examineMode = node.containsKey("examineMode") ? node.getIntValue("examineMode") : 1;
        task.setExamineMode(ExamineMode.values()[examineMode - 1]);

        taskMapper.insert(task);

        List<AssigneeInfo> assignees = resolveAssignees(node, instance.getApplicantId(), selectedApprovers);
        if (assignees.isEmpty()) {
            throw new BusinessException("节点[" + node.getString("nodeName") + "]未能解析到审批人，请检查是否需要自选审批人");
        }

        int seq = 0;
        for (AssigneeInfo a : assignees) {
            WfTaskAssignee assignee = new WfTaskAssignee();
            assignee.setTenantId(TenantContextHolder.getTenantId());
            assignee.setTaskId(task.getId());
            assignee.setInstanceId(instance.getId());
            assignee.setUserId(a.userId);
            assignee.setUserName(a.userName);
            assignee.setSeq(++seq);
            assignee.setStatus(AssigneeStatus.PENDING);
            assigneeMapper.insert(assignee);
        }

        log.info("创建审批任务: instanceId={}, nodeId={}, nodeName={}, assignees={}",
                instance.getId(), task.getNodeId(), task.getNodeName(), assignees.size());
    }

    /**
     * 创建抄送任务
     */
    private void createSendTask(WfInstance instance, JSONObject node) {
        WfTask task = new WfTask();
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setInstanceId(instance.getId());
        task.setNodeId(node.getString("nodeId"));
        task.setNodeName(node.getString("nodeName"));
        task.setNodeType(NodeType.SEND);
        task.setStatus(TaskStatus.COMPLETED); // 抄送节点直接完成
        task.setExamineMode(ExamineMode.OR_SIGN);

        taskMapper.insert(task);

        // 解析抄送人
        JSONArray userList = node.getJSONArray("nodeUserList");
        if (userList != null) {
            List<Long> ccUserIds = new ArrayList<>();
            for (int i = 0; i < userList.size(); i++) {
                JSONObject u = userList.getJSONObject(i);
                Long userId = u.getLong("id");
                String userName = u.getString("name");
                
                WfTaskAssignee assignee = new WfTaskAssignee();
                assignee.setTenantId(TenantContextHolder.getTenantId());
                assignee.setTaskId(task.getId());
                assignee.setInstanceId(instance.getId());
                assignee.setUserId(userId);
                assignee.setUserName(userName);
                assignee.setSeq(i + 1);
                assignee.setStatus(AssigneeStatus.APPROVED); // 抄送即已通知
                assigneeMapper.insert(assignee);
                
                ccUserIds.add(userId);
            }
            
            // 发送抄送消息通知
            if (!ccUserIds.isEmpty()) {
                String title = "抄送通知：" + instance.getTitle();
                String content = instance.getApplicantName() + " 提交的【" + instance.getTemplateName() + "】已抄送给您";
                messageService.sendToUsers(ccUserIds, title, content);
            }
        }

        log.info("创建抄送任务: instanceId={}, nodeName={}", instance.getId(), task.getNodeName());
    }

    /**
     * 解析审批人列表（公开方法）
     */
    public List<AssigneeInfo> resolveAssignees(JSONObject node, Long applicantId) {
        return resolveAssignees(node, applicantId, Collections.emptyMap());
    }

    public List<AssigneeInfo> resolveAssignees(JSONObject node, Long applicantId, 
                                                Map<String, List<Long>> selectedApprovers) {
        int setType = node.getIntValue("setType");
        String nodeId = node.getString("nodeId");
        List<AssigneeInfo> result = new ArrayList<>();

        switch (setType) {
            case 1: // 指定成员
                JSONArray userList = node.getJSONArray("nodeUserList");
                if (userList != null) {
                    for (int i = 0; i < userList.size(); i++) {
                        JSONObject u = userList.getJSONObject(i);
                        result.add(new AssigneeInfo(u.getLong("id"), u.getString("name")));
                    }
                }
                break;

            case 2: // 主管
                int examineLevel = node.containsKey("examineLevel") ? node.getIntValue("examineLevel") : 1;
                AssigneeInfo leader = orgStructureService.getNthLevelLeader(applicantId, examineLevel);
                if (leader != null) {
                    result.add(leader);
                } else {
                    log.warn("未找到用户[{}]的第{}级主管", applicantId, examineLevel);
                }
                break;

            case 3: // 角色
                JSONArray roleList = node.getJSONArray("nodeRoleList");
                if (roleList != null) {
                    for (int i = 0; i < roleList.size(); i++) {
                        JSONObject role = roleList.getJSONObject(i);
                        Long roleId = role.getLong("id");
                        List<AssigneeInfo> roleUsers = getUsersByRoleId(roleId);
                        result.addAll(roleUsers);
                    }
                }
                break;

            case 4: // 发起人自选
                if (selectedApprovers != null && selectedApprovers.containsKey(nodeId)) {
                    List<Long> userIds = selectedApprovers.get(nodeId);
                    for (Long userId : userIds) {
                        SysUser user = userMapper.selectOneById(userId);
                        if (user != null) {
                            result.add(new AssigneeInfo(user.getId(), user.getNickname()));
                        }
                    }
                }
                if (result.isEmpty()) {
                    log.warn("节点[{}]需要自选审批人，但未提供", node.getString("nodeName"));
                }
                break;

            case 5: // 发起人自己
                addApplicantSelf(applicantId, result);
                break;

            case 7: // 连续多级主管
                int directorMode = node.containsKey("directorMode") ? node.getIntValue("directorMode") : 0;
                int maxLevel;
                if (directorMode == 1 && node.containsKey("directorLevel")) {
                    maxLevel = node.getIntValue("directorLevel");
                } else {
                    maxLevel = 0; // 0表示直到最上层主管
                }
                List<AssigneeInfo> leaders = orgStructureService.getMultiLevelLeaders(applicantId, maxLevel);
                if (!leaders.isEmpty()) {
                    result.addAll(leaders);
                } else {
                    log.warn("未找到用户[{}]的连续多级主管", applicantId);
                }
                break;
        }

        Set<Long> seen = new HashSet<>();
        result.removeIf(a -> !seen.add(a.userId));

        return result;
    }

    private void addApplicantSelf(Long applicantId, List<AssigneeInfo> result) {
        SysUser user = userMapper.selectOneById(applicantId);
        if (user != null) {
            result.add(new AssigneeInfo(user.getId(), user.getNickname()));
        }
    }

    private List<AssigneeInfo> getUsersByRoleId(Long roleId) {
        List<AssigneeInfo> result = new ArrayList<>();
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysUserRole::getRoleId).eq(roleId);
        List<SysUserRole> userRoles = userRoleMapper.selectListByQuery(wrapper);
        for (SysUserRole ur : userRoles) {
            SysUser user = userMapper.selectOneById(ur.getUserId());
            if (user != null) {
                result.add(new AssigneeInfo(user.getId(), user.getNickname()));
            }
        }
        return result;
    }

    /**
     * 检查任务是否完成（根据审批方式）
     * @return null=未完成, true=通过, false=拒绝
     */
    public Boolean checkTaskCompletion(WfTask task) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(task.getId())
                // 当前读：并发审批时必须看到彼此已提交的最新状态，否则会签双方互相等待导致任务卡死
                .forUpdate();
        List<WfTaskAssignee> assignees = assigneeMapper.selectListByQuery(wrapper);

        if (task.getExamineMode() == null || task.getExamineMode() == ExamineMode.SEQUENTIAL) {
            // 依次审批：按 seq 顺序，当前 seq 的人必须审批后才轮到下一个
            return checkSequential(assignees);
        } else if (task.getExamineMode() == ExamineMode.COUNTERSIGN) {
            // 会签：所有人必须通过
            return checkCountersign(assignees);
        } else if (task.getExamineMode() == ExamineMode.OR_SIGN) {
            // 或签：任一人通过即可
            return checkOrSign(assignees);
        }
        return null;
    }

    private Boolean checkSequential(List<WfTaskAssignee> assignees) {
        assignees.sort(Comparator.comparingInt(WfTaskAssignee::getSeq));
        for (WfTaskAssignee a : assignees) {
            if (a.getStatus() == AssigneeStatus.REJECTED) return false;
            if (a.getStatus() == AssigneeStatus.PENDING) return null; // 还没轮到
        }
        return true; // 全部通过
    }

    private Boolean checkCountersign(List<WfTaskAssignee> assignees) {
        boolean allDone = true;
        for (WfTaskAssignee a : assignees) {
            if (a.getStatus() == AssigneeStatus.REJECTED) return false;
            if (a.getStatus() == AssigneeStatus.PENDING) allDone = false;
        }
        return allDone ? true : null;
    }

    private Boolean checkOrSign(List<WfTaskAssignee> assignees) {
        boolean allRejected = true;
        for (WfTaskAssignee a : assignees) {
            if (a.getStatus() == AssigneeStatus.APPROVED) return true;
            if (a.getStatus() != AssigneeStatus.REJECTED) allRejected = false;
        }
        return allRejected ? false : null;
    }

    /**
     * 获取实例当前待处理的任务
     */
    public WfTask getCurrentPendingTask(Long instanceId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTask::getInstanceId).eq(instanceId)
                .and(WfTask::getStatus).eq(TaskStatus.PENDING)
                .orderBy(WfTask::getCreateTime, true);
        return taskMapper.selectOneByQuery(wrapper);
    }

    // ==================== 内部类 ====================

    public record AssigneeInfo(Long userId, String userName) {}
}
