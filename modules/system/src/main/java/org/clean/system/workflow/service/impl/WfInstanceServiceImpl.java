package org.clean.system.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.workflow.dto.ApprovalDTO;
import org.clean.system.workflow.dto.InstanceQueryDTO;
import org.clean.system.workflow.dto.ResubmitDTO;
import org.clean.system.workflow.dto.StartApprovalDTO;
import org.clean.system.workflow.entity.WfInstance;
import org.clean.system.workflow.entity.WfTask;
import org.clean.system.workflow.entity.WfTaskAssignee;
import org.clean.system.workflow.entity.WfTemplate;
import org.clean.system.workflow.enums.*;
import org.clean.system.workflow.mapper.WfInstanceMapper;
import org.clean.system.workflow.mapper.WfTaskAssigneeMapper;
import org.clean.system.workflow.mapper.WfTaskMapper;
import org.clean.system.workflow.mapper.WfTemplateMapper;
import org.clean.system.workflow.service.WfInstanceService;
import org.clean.system.workflow.service.WfProcessEngine;
import org.clean.system.workflow.vo.InstanceVO;
import org.clean.system.workflow.entity.WfRecord;
import org.clean.system.workflow.mapper.WfRecordMapper;
import org.clean.system.workflow.vo.RecordVO;
import org.clean.system.workflow.vo.TaskAssigneeVO;
import org.clean.system.workflow.vo.TaskVO;
import org.clean.system.workflow.event.ApprovalCompleteEvent;
import org.clean.system.workflow.event.ApprovalResubmitEvent;
import org.clean.system.workflow.event.ApprovalStartedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WfInstanceServiceImpl implements WfInstanceService {

    private final WfInstanceMapper instanceMapper;
    private final WfTemplateMapper templateMapper;
    private final WfTaskMapper taskMapper;
    private final WfTaskAssigneeMapper assigneeMapper;
    private final WfRecordMapper recordMapper;
    private final SysUserMapper userMapper;
    private final WfProcessEngine processEngine;
    private final ApplicationEventPublisher eventPublisher;
    private final StringRedisTemplate stringRedisTemplate;
    private final org.clean.system.message.service.SysMessageService messageService;
    /** 各业务模块注册的字段目录提供者（运行时按 bizType 分发），用于发起审批时后端权威补全 formData */
    private final List<org.clean.common.workflow.spi.WorkflowBizFieldProvider> bizFieldProviders;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long start(StartApprovalDTO dto) {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }

        // 发起审批一律以模板ID定位模板（模块绑定信息不再冗余到模板，见配置字段流程）
        WfTemplate template;
        if (dto.getTemplateId() == null) {
            throw new BusinessException("请指定流程模板ID");
        }
        template = templateMapper.selectOneById(dto.getTemplateId());
        if (template == null) {
            throw new BusinessException("流程模板不存在");
        }
        
        if (template.getState() == null || template.getState() != 1) {
            throw new BusinessException("流程模板未启用");
        }
        if (template.getProcessDefinition() == null || template.getProcessDefinition().isBlank()) {
            throw new BusinessException("审批模板未配置流程定义");
        }

        // 创建流程实例
        WfInstance instance = new WfInstance();
        instance.setTenantId(TenantContextHolder.getTenantId());
        instance.setTemplateId(template.getId());
        instance.setTemplateName(template.getName());
        instance.setTitle(dto.getTitle());
        // 模板分两种发起模式（与模板类型一一对应）：
        // 1) 模块发起模板(templateType=2)：系统内某模块需要审核，必须关联该模块业务数据，
        //    业务模块标识取模板自身绑定的 bizType（配置字段时选择），前端/业务调用方无需感知；
        //    个别旧模板未绑定模块时，兼容调用方显式传 bizType，再兜底记 menu。
        // 2) 动态表单模板(templateType=1)：发起人填写"自己设计的动态表单"再走审批，与任何业务无关，
        //    没有 bizId，bizType 统一记 menu 便于区分，不参与业务数据关联。
        boolean systemBizTemplate = Integer.valueOf(2).equals(template.getTemplateType());
        boolean bizTypeBound = template.getBizType() != null && !template.getBizType().isBlank();
        if (systemBizTemplate && dto.getBizId() != null
                && !bizTypeBound && (dto.getBizType() == null || dto.getBizType().isBlank())) {
            // 业务数据都带了却没有业务模块标识，后续审批回调必然找不到业务，属于模板配置遗漏，直接暴露
            throw new BusinessException("模板[" + template.getName() + "]未绑定业务模块，请先在模板管理-配置字段中选择业务模块");
        }
        String bizType;
        if (systemBizTemplate) {
            bizType = bizTypeBound
                    ? template.getBizType()
                    : (dto.getBizType() != null && !dto.getBizType().isBlank() ? dto.getBizType() : "menu");
        } else {
            bizType = "menu";
        }
        instance.setBizType(bizType);
        // 模块发起模板才有业务主键；动态表单发起时 bizId 为空（对应列已允许 NULL）
        instance.setBizId(systemBizTemplate ? dto.getBizId() : null);
        instance.setApplicantId(currentUser.getUserId());
        instance.setApplicantName(currentUser.getNickname());
        instance.setProcessDefinition(template.getProcessDefinition());
        // 若该业务已接入字段目录提供者，则后端按业务快照权威补全 formData（见 enrichFormDataWithBizSnapshot）
        Object filledFormData = enrichFormDataWithBizSnapshot(bizType, dto.getBizId(), template.getBizDisplaySchema(), dto.getFormData());
        instance.setFormData(filledFormData != null
                ? JSON.toJSONString(filledFormData)
                : (dto.getFormData() != null ? JSON.toJSONString(dto.getFormData()) : null));
        instance.setSelectedApprovers(dto.getSelectedApprovers() != null ? JSON.toJSONString(dto.getSelectedApprovers()) : null);
        instance.setStatus(InstanceStatus.PENDING);
        instanceMapper.insert(instance);

        log.info("发起审批: templateId={}, processDefinition={}", template.getId(), template.getProcessDefinition());

        JSONObject root = JSON.parseObject(template.getProcessDefinition());
        log.info("解析流程定义: root type={}, hasChildNode={}", 
                root.getIntValue("type"), 
                root.containsKey("childNode"));
        
        JSONObject firstNode = processEngine.findFirstActionableNode(root);
        log.info("第一个可执行节点: {}", firstNode != null ? 
                "type=" + firstNode.getIntValue("type") + ", nodeName=" + firstNode.getString("nodeName") : "null");

        // formData统一为{field: value}格式，转换为Map用于条件分支判断
        Map<String, Object> formDataMap = convertFormDataToMap(filledFormData != null ? filledFormData : dto.getFormData());
        Map<String, List<Long>> selectedApprovers = dto.getSelectedApprovers() != null 
                ? dto.getSelectedApprovers() : Collections.emptyMap();
        boolean hasNext = processEngine.activateNode(instance, firstNode, formDataMap, selectedApprovers);

        if (!hasNext) {
            // 没有审批节点，直接通过
            instance.setStatus(InstanceStatus.APPROVED);
            instance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(instance);
            // 发布审批完成事件
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId(), InstanceStatus.APPROVED, instance.getTenantId()));
        } else {
            // 有审批节点，发布审批发起事件
            eventPublisher.publishEvent(new ApprovalStartedEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId()));
        }

        log.info("发起审批：instanceId={}, title={}, applicant={}",
                instance.getId(), dto.getTitle(), currentUser.getNickname());
        return instance.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApprovalDTO dto) {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }

        WfInstance instance = instanceMapper.selectOneById(dto.getInstanceId());
        if (instance == null) {
            throw new BusinessException("流程实例不存在");
        }

        // 并发防护：锁定实例行并校验状态（防止与撤销/完结操作竞争）
        instance = instanceMapper.selectOneByQuery(QueryWrapper.create()
                .where(WfInstance::getId).eq(instance.getId())
                .forUpdate());
        if (instance == null || instance.getStatus() != InstanceStatus.PENDING) {
            throw new BusinessException("该流程已结束，无法审批");
        }

        // 找到当前待处理的任务
        WfTask currentTask = processEngine.getCurrentPendingTask(instance.getId());
        if (currentTask == null) {
            throw new BusinessException("当前没有待处理的审批任务");
        }

        // 并发防护：锁定任务行并校验仍待处理。
        // 会签/或签多人同时提交时在此处串行化：后到者等待先到者提交事务后，
        // FOR UPDATE 当前读能拿到最新状态——否则快照读会让双方都"等待对方"导致任务永久卡死。
        currentTask = taskMapper.selectOneByQuery(QueryWrapper.create()
                .where(WfTask::getId).eq(currentTask.getId())
                .and(WfTask::getStatus).eq(TaskStatus.PENDING)
                .forUpdate());
        if (currentTask == null) {
            throw new BusinessException("该任务已被其他审批人处理");
        }

        // 找到当前用户在该任务中的 assignee 记录
        WfTaskAssignee myAssignee = findMyAssignee(currentTask, currentUser.getUserId());
        if (myAssignee == null) {
            throw new BusinessException("您不是当前审批人，无法操作");
        }

        // 依次审批模式下，检查是否轮到当前用户
        if (currentTask.getExamineMode() == ExamineMode.SEQUENTIAL) {
            checkSequentialTurn(currentTask, myAssignee);
        }

        ApprovalAction action = ApprovalAction.values()[dto.getAction() - 1];

        switch (action) {
            case APPROVE -> handleApprove(instance, currentTask, myAssignee, dto.getComment());
            case REJECT -> handleReject(instance, currentTask, myAssignee, dto.getComment());
            case ROLLBACK -> handleRollback(instance, currentTask, myAssignee, dto.getComment());
            case TRANSFER -> handleTransfer(instance, currentTask, myAssignee, dto);
        }

        log.info("审批操作：instanceId={}, action={}, user={}",
                instance.getId(), action.getDesc(), currentUser.getNickname());
    }

    private void createRecord(WfInstance instance, WfTask task, WfTaskAssignee assignee, int action, String comment, Long transferToId, String transferToName) {
        WfRecord record = new WfRecord();
        record.setTenantId(TenantContextHolder.getTenantId());
        record.setInstanceId(instance.getId());
        record.setTaskId(task.getId());
        record.setNodeId(task.getNodeId());
        record.setNodeName(task.getNodeName());
        record.setApproverId(assignee.getUserId());
        record.setApproverName(assignee.getUserName());
        record.setAction(action);
        record.setComment(comment);
        record.setTransferToId(transferToId);
        record.setTransferToName(transferToName);
        recordMapper.insert(record);
    }

    private void handleApprove(WfInstance instance, WfTask task, WfTaskAssignee assignee, String comment) {
        createRecord(instance, task, assignee, 1, comment, null, null);

        assignee.setStatus(AssigneeStatus.APPROVED);
        assignee.setComment(comment);
        assignee.setFinishTime(LocalDateTime.now());
        assigneeMapper.update(assignee);

        // 检查任务是否完成
        Boolean completion = processEngine.checkTaskCompletion(task);
        if (completion == null) {
            return; // 还未完成（会签/依次 等待其他人）
        }

        if (completion) {
            // 任务通过 → 推进到下一个节点
            task.setStatus(TaskStatus.COMPLETED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);

            advanceAfterTaskCompleted(instance, task);
        } else {
            // 任务被拒绝（或签场景下全部拒绝）
            task.setStatus(TaskStatus.REJECTED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);

            instance.setStatus(InstanceStatus.REJECTED);
            instance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(instance);
            // 发布审批拒绝事件
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId(), InstanceStatus.REJECTED, instance.getTenantId()));
        }
    }

    private void handleReject(WfInstance instance, WfTask task, WfTaskAssignee assignee, String comment) {
        createRecord(instance, task, assignee, 2, comment, null, null);

        assignee.setStatus(AssigneeStatus.REJECTED);
        assignee.setComment(comment);
        assignee.setFinishTime(LocalDateTime.now());
        assigneeMapper.update(assignee);

        // 检查任务状态
        Boolean completion = processEngine.checkTaskCompletion(task);
        if (completion != null && !completion) {
            // 确认拒绝 → 结束流程
            task.setStatus(TaskStatus.REJECTED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);

            instance.setStatus(InstanceStatus.REJECTED);
            instance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(instance);
            // 发布审批拒绝事件
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId(), InstanceStatus.REJECTED, instance.getTenantId()));
        }
        // 或签模式下，一个人拒绝不影响，等其他人
    }

    private void handleRollback(WfInstance instance, WfTask task, WfTaskAssignee assignee, String comment) {
        createRecord(instance, task, assignee, 3, comment != null ? comment : "回退", null, null);

        QueryWrapper prevWrapper = QueryWrapper.create()
                .where(WfTask::getInstanceId).eq(instance.getId())
                .and(WfTask::getStatus).eq(TaskStatus.COMPLETED)
                .and(WfTask::getNodeType).eq(NodeType.APPROVER)
                .orderBy(WfTask::getCreateTime, false);
        WfTask prevTask = taskMapper.selectOneByQuery(prevWrapper);
        if (prevTask == null) {
            throw new BusinessException("已是第一个审批节点，无法回退");
        }

        assignee.setStatus(AssigneeStatus.ROLLBACK);
        assignee.setComment(comment != null ? comment : "回退");
        assignee.setFinishTime(LocalDateTime.now());
        assigneeMapper.update(assignee);

        task.setStatus(TaskStatus.REJECTED);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.update(task);

        QueryWrapper currentAssigneeWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(task.getId())
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING);
        List<WfTaskAssignee> currentPendingAssignees = assigneeMapper.selectListByQuery(currentAssigneeWrapper);
        for (WfTaskAssignee pendingAssignee : currentPendingAssignees) {
            pendingAssignee.setStatus(AssigneeStatus.ROLLBACK);
            pendingAssignee.setComment("任务已回退");
            pendingAssignee.setFinishTime(LocalDateTime.now());
            assigneeMapper.update(pendingAssignee);
        }

        prevTask.setStatus(TaskStatus.PENDING);
        prevTask.setFinishTime(null);
        taskMapper.update(prevTask);

        QueryWrapper prevAssigneeWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(prevTask.getId())
                .and(WfTaskAssignee::getStatus).in(AssigneeStatus.APPROVED, AssigneeStatus.TRANSFERRED)
                .orderBy(WfTaskAssignee::getFinishTime, false);
        WfTaskAssignee lastApprover = assigneeMapper.selectOneByQuery(prevAssigneeWrapper);

        if (lastApprover != null && lastApprover.getStatus() == AssigneeStatus.TRANSFERRED) {
            QueryWrapper deleteWrapper = QueryWrapper.create()
                    .where(WfTaskAssignee::getTaskId).eq(prevTask.getId())
                    .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.APPROVED);
            assigneeMapper.deleteByQuery(deleteWrapper);

            lastApprover.setStatus(AssigneeStatus.PENDING);
            lastApprover.setComment(null);
            lastApprover.setFinishTime(null);
            lastApprover.setTransferToId(null);
            lastApprover.setTransferToName(null);
            assigneeMapper.update(lastApprover);
        } else if (lastApprover != null) {
            lastApprover.setStatus(AssigneeStatus.PENDING);
            lastApprover.setComment(null);
            lastApprover.setFinishTime(null);
            assigneeMapper.update(lastApprover);
        } else {
            QueryWrapper allPrevAssigneeWrapper = QueryWrapper.create()
                    .where(WfTaskAssignee::getTaskId).eq(prevTask.getId());
            List<WfTaskAssignee> prevAssignees = assigneeMapper.selectListByQuery(allPrevAssigneeWrapper);
            for (WfTaskAssignee prevAssignee : prevAssignees) {
                prevAssignee.setStatus(AssigneeStatus.PENDING);
                prevAssignee.setComment(null);
                prevAssignee.setFinishTime(null);
                assigneeMapper.update(prevAssignee);
            }
        }

        log.info("流程回退: instanceId={}, 从节点[{}]回退到节点[{}]", 
                instance.getId(), task.getNodeName(), prevTask.getNodeName());
    }

    private void handleTransfer(WfInstance instance, WfTask task, WfTaskAssignee assignee, ApprovalDTO dto) {
        if (dto.getTransferToId() == null) {
            throw new BusinessException("转交目标用户不能为空");
        }
        SysUser transferTo = userMapper.selectOneById(dto.getTransferToId());
        if (transferTo == null) {
            throw new BusinessException("转交目标用户不存在");
        }

        createRecord(instance, task, assignee, 4, dto.getComment(), dto.getTransferToId(), transferTo.getNickname());

        assignee.setStatus(AssigneeStatus.TRANSFERRED);
        assignee.setComment(dto.getComment());
        assignee.setTransferToId(dto.getTransferToId());
        assignee.setTransferToName(transferTo.getNickname());
        assignee.setFinishTime(LocalDateTime.now());
        assigneeMapper.update(assignee);

        // 创建转交后的新 assignee 记录
        WfTaskAssignee newAssignee = new WfTaskAssignee();
        newAssignee.setTenantId(TenantContextHolder.getTenantId());
        newAssignee.setTaskId(task.getId());
        newAssignee.setInstanceId(instance.getId());
        newAssignee.setUserId(dto.getTransferToId());
        newAssignee.setUserName(transferTo.getNickname());
        newAssignee.setSeq(assignee.getSeq()); // 继承顺序
        newAssignee.setStatus(AssigneeStatus.PENDING);
        assigneeMapper.insert(newAssignee);
    }

    /**
     * 任务完成后推进到下一节点；无下一节点时结束流程并发布审批通过事件
     */
    private void advanceAfterTaskCompleted(WfInstance instance, WfTask task) {
        JSONObject root = JSON.parseObject(instance.getProcessDefinition());
        JSONObject currentNode = processEngine.findNodeById(root, task.getNodeId());
        // formData可能是数组格式或对象格式，需要转换
        Map<String, Object> formData = convertFormDataToMap(
                instance.getFormData() != null ? JSON.parse(instance.getFormData()) : null);
        @SuppressWarnings("unchecked")
        Map<String, List<Long>> selectedApprovers = instance.getSelectedApprovers() != null
                ? JSON.parseObject(instance.getSelectedApprovers(), Map.class)
                : Collections.emptyMap();

        boolean hasNext = processEngine.advanceToNext(instance, currentNode, formData, selectedApprovers);
        if (!hasNext) {
            // 流程结束
            instance.setStatus(InstanceStatus.APPROVED);
            instance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(instance);
            // 发布审批通过事件
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId(), InstanceStatus.APPROVED, instance.getTenantId()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long instanceId) {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }

        WfInstance instance = instanceMapper.selectOneById(instanceId);
        if (instance == null) {
            throw new BusinessException("流程实例不存在");
        }
        if (!instance.getApplicantId().equals(currentUser.getUserId())) {
            throw new BusinessException("只有申请人可以撤回");
        }
        if (instance.getStatus() != InstanceStatus.PENDING) {
            throw new BusinessException("该流程已结束，无法撤回");
        }

        instance.setStatus(InstanceStatus.CANCELLED);
        instance.setFinishTime(LocalDateTime.now());
        instanceMapper.update(instance);

        // 取消所有待处理的任务
        QueryWrapper taskWrapper = QueryWrapper.create()
                .where(WfTask::getInstanceId).eq(instanceId)
                .and(WfTask::getStatus).eq(TaskStatus.PENDING);
        List<WfTask> pendingTasks = taskMapper.selectListByQuery(taskWrapper);
        for (WfTask task : pendingTasks) {
            task.setStatus(TaskStatus.REJECTED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);
        }

        // 发布审批取消事件
        eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                instance.getBizType(), instance.getBizId(), InstanceStatus.CANCELLED, instance.getTenantId()));

        log.info("撤回审批：instanceId={}, user={}", instanceId, currentUser.getNickname());
    }

    @Override
    public InstanceVO getDetail(Long instanceId) {
        WfInstance instance = instanceMapper.selectOneById(instanceId);
        if (instance == null) {
            throw new BusinessException("流程实例不存在");
        }
        return toVOWithTasks(instance);
    }

    @Override
    public InstanceVO getByBiz(String bizType, Long bizId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfInstance::getBizType).eq(bizType)
                .and(WfInstance::getBizId).eq(bizId)
                .orderBy(WfInstance::getCreateTime, false);
        WfInstance instance = instanceMapper.selectOneByQuery(wrapper);
        if (instance == null) {
            return null;
        }
        return toVOWithTasks(instance);
    }

    @Override
    public Page<InstanceVO> getMyApplied(Page<WfInstance> page, InstanceQueryDTO query) {
        Long userId = getCurrentUserId();
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfInstance::getApplicantId).eq(userId);
        if (query != null) {
            if (query.getTitle() != null && !query.getTitle().isBlank()) {
                wrapper.and(WfInstance::getTitle).like(query.getTitle());
            }
            if (query.getBizType() != null && !query.getBizType().isBlank()) {
                wrapper.and(WfInstance::getBizType).eq(query.getBizType());
            }
            if (query.getStatus() != null) {
                wrapper.and(WfInstance::getStatus).eq(InstanceStatus.values()[query.getStatus()]);
            }
        }
        wrapper.orderBy(WfInstance::getCreateTime, false);
        Page<WfInstance> entityPage = instanceMapper.paginate(page, wrapper);
        List<InstanceVO> voList = entityPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new Page<>(voList, page.getPageNumber(), page.getPageSize(), entityPage.getTotalRow());
    }

    @Override
    public Page<InstanceVO> getMyPending(Page<WfInstance> page, InstanceQueryDTO query) {
        Long userId = getCurrentUserId();
        QueryWrapper assigneeWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING);
        List<WfTaskAssignee> pendingAssignees = assigneeMapper.selectListByQuery(assigneeWrapper);

        if (pendingAssignees.isEmpty()) {
            return new Page<>(new ArrayList<>(), page.getPageNumber(), page.getPageSize(), 0);
        }

        List<Long> instanceIds = pendingAssignees.stream()
                .map(WfTaskAssignee::getInstanceId)
                .distinct()
                .collect(Collectors.toList());

        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfInstance::getId).in(instanceIds)
                .and(WfInstance::getStatus).eq(InstanceStatus.PENDING);
        if (query != null) {
            if (query.getTitle() != null && !query.getTitle().isBlank()) {
                wrapper.and(WfInstance::getTitle).like(query.getTitle());
            }
            if (query.getBizType() != null && !query.getBizType().isBlank()) {
                wrapper.and(WfInstance::getBizType).eq(query.getBizType());
            }
        }
        wrapper.orderBy(WfInstance::getCreateTime, false);
        Page<WfInstance> entityPage = instanceMapper.paginate(page, wrapper);
        List<InstanceVO> voList = entityPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new Page<>(voList, page.getPageNumber(), page.getPageSize(), entityPage.getTotalRow());
    }

    @Override
    public Page<InstanceVO> getMyApproved(Page<WfInstance> page, InstanceQueryDTO query) {
        Long userId = getCurrentUserId();
        QueryWrapper assigneeWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).ne(AssigneeStatus.PENDING);
        List<WfTaskAssignee> doneAssignees = assigneeMapper.selectListByQuery(assigneeWrapper);

        if (doneAssignees.isEmpty()) {
            return new Page<>(new ArrayList<>(), page.getPageNumber(), page.getPageSize(), 0);
        }

        List<Long> instanceIds = doneAssignees.stream()
                .map(WfTaskAssignee::getInstanceId)
                .distinct()
                .collect(Collectors.toList());

        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfInstance::getId).in(instanceIds);
        if (query != null) {
            if (query.getTitle() != null && !query.getTitle().isBlank()) {
                wrapper.and(WfInstance::getTitle).like(query.getTitle());
            }
            if (query.getStatus() != null) {
                wrapper.and(WfInstance::getStatus).eq(InstanceStatus.values()[query.getStatus()]);
            }
            if (query.getApplicantName() != null && !query.getApplicantName().isBlank()) {
                wrapper.and(WfInstance::getApplicantName).like(query.getApplicantName());
            }
        }
        wrapper.orderBy(WfInstance::getCreateTime, false);
        Page<WfInstance> entityPage = instanceMapper.paginate(page, wrapper);
        List<InstanceVO> voList = entityPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new Page<>(voList, page.getPageNumber(), page.getPageSize(), entityPage.getTotalRow());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long resubmit(ResubmitDTO dto) {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }

        WfInstance originalInstance = instanceMapper.selectOneById(dto.getInstanceId());
        if (originalInstance == null) {
            throw new BusinessException("原流程实例不存在");
        }
        if (!originalInstance.getApplicantId().equals(currentUser.getUserId())) {
            throw new BusinessException("只有申请人可以重新发起");
        }
        if (originalInstance.getStatus() != InstanceStatus.REJECTED) {
            throw new BusinessException("只有被拒绝的流程可以重新发起");
        }

        WfTemplate template = templateMapper.selectOneById(originalInstance.getTemplateId());
        if (template == null || template.getState() != 1) {
            throw new BusinessException("流程模板不存在或未启用");
        }

        WfRecord resubmitRecord = new WfRecord();
        resubmitRecord.setTenantId(TenantContextHolder.getTenantId());
        resubmitRecord.setInstanceId(originalInstance.getId());
        resubmitRecord.setTaskId(null);
        resubmitRecord.setNodeId(null);
        resubmitRecord.setNodeName("发起人");
        resubmitRecord.setApproverId(currentUser.getUserId());
        resubmitRecord.setApproverName(currentUser.getNickname());
        resubmitRecord.setAction(5);
        resubmitRecord.setComment("重新发起申请");
        recordMapper.insert(resubmitRecord);

        WfInstance newInstance = new WfInstance();
        newInstance.setTenantId(TenantContextHolder.getTenantId());
        newInstance.setTemplateId(template.getId());        newInstance.setTemplateName(template.getName());
        newInstance.setTitle(dto.getTitle() != null && !dto.getTitle().isBlank() 
                ? dto.getTitle() : originalInstance.getTitle());
        newInstance.setBizType(originalInstance.getBizType());
        newInstance.setBizId(originalInstance.getBizId());
        newInstance.setApplicantId(currentUser.getUserId());
        newInstance.setApplicantName(currentUser.getNickname());
        newInstance.setProcessDefinition(template.getProcessDefinition());
        newInstance.setParentInstanceId(originalInstance.getId());
        
        if (dto.getFormData() != null) {
            newInstance.setFormData(JSON.toJSONString(dto.getFormData()));
        } else {
            newInstance.setFormData(originalInstance.getFormData());
        }
        
        if (dto.getSelectedApprovers() != null) {
            newInstance.setSelectedApprovers(JSON.toJSONString(dto.getSelectedApprovers()));
        } else {
            newInstance.setSelectedApprovers(originalInstance.getSelectedApprovers());
        }
        
        newInstance.setStatus(InstanceStatus.PENDING);
        instanceMapper.insert(newInstance);
        // 通知业务模块更新 instanceId 指针到新实例（同事务内同步执行，保证原子性）
        eventPublisher.publishEvent(new ApprovalResubmitEvent(this, originalInstance.getId(),
                newInstance.getId(), newInstance.getBizType(), newInstance.getBizId()));

        log.info("重新发起审批: newInstanceId={}, originalInstanceId={}", newInstance.getId(), originalInstance.getId());

        JSONObject root = JSON.parseObject(template.getProcessDefinition());
        JSONObject firstNode = processEngine.findFirstActionableNode(root);

        // formData可能是数组格式或对象格式，需要转换
        Map<String, Object> formData = convertFormDataToMap(
                newInstance.getFormData() != null ? JSON.parse(newInstance.getFormData()) : null);
        @SuppressWarnings("unchecked")
        Map<String, List<Long>> selectedApprovers = newInstance.getSelectedApprovers() != null
                ? JSON.parseObject(newInstance.getSelectedApprovers(), Map.class)
                : Collections.emptyMap();
        boolean hasNext = processEngine.activateNode(newInstance, firstNode, formData, selectedApprovers);

        if (!hasNext) {
            newInstance.setStatus(InstanceStatus.APPROVED);
            newInstance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(newInstance);
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, newInstance.getId(),
                    newInstance.getBizType(), newInstance.getBizId(), InstanceStatus.APPROVED, newInstance.getTenantId()));
        }

        log.info("重新发起审批完成：newInstanceId={}, title={}", newInstance.getId(), newInstance.getTitle());
        return newInstance.getId();
    }

    @Override
    public Page<InstanceVO> getMyCc(Page<WfInstance> page, InstanceQueryDTO query) {
        Long userId = getCurrentUserId();
        // 查找抄送给我的记录（nodeType=2 且我是assignee）
        QueryWrapper ccWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId);
        List<WfTaskAssignee> ccAssignees = assigneeMapper.selectListByQuery(ccWrapper);

        if (ccAssignees.isEmpty()) {
            return new Page<>(new ArrayList<>(), page.getPageNumber(), page.getPageSize(), 0);
        }

        // 过滤出抄送节点的任务
        List<Long> taskIds = ccAssignees.stream()
                .map(WfTaskAssignee::getTaskId)
                .distinct()
                .collect(Collectors.toList());
        
        QueryWrapper taskWrapper = QueryWrapper.create()
                .where(WfTask::getId).in(taskIds)
                .and(WfTask::getNodeType).eq(NodeType.SEND);
        List<WfTask> ccTasks = taskMapper.selectListByQuery(taskWrapper);
        
        if (ccTasks.isEmpty()) {
            return new Page<>(new ArrayList<>(), page.getPageNumber(), page.getPageSize(), 0);
        }

        List<Long> instanceIds = ccTasks.stream()
                .map(WfTask::getInstanceId)
                .distinct()
                .collect(Collectors.toList());

        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfInstance::getId).in(instanceIds);
        if (query != null) {
            if (query.getTitle() != null && !query.getTitle().isBlank()) {
                wrapper.and(WfInstance::getTitle).like(query.getTitle());
            }
            if (query.getBizType() != null && !query.getBizType().isBlank()) {
                wrapper.and(WfInstance::getBizType).eq(query.getBizType());
            }
        }
        wrapper.orderBy(WfInstance::getCreateTime, false);
        Page<WfInstance> entityPage = instanceMapper.paginate(page, wrapper);
        List<InstanceVO> voList = entityPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new Page<>(voList, page.getPageNumber(), page.getPageSize(), entityPage.getTotalRow());
    }

    // ============ 辅助方法 ============

    private WfTaskAssignee findMyAssignee(WfTask task, Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(task.getId())
                .and(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING);
        return assigneeMapper.selectOneByQuery(wrapper);
    }

    private void checkSequentialTurn(WfTask task, WfTaskAssignee myAssignee) {
        // 找到当前任务中 seq 最小的待处理 assignee
        QueryWrapper wrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(task.getId())
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING)
                .orderBy(WfTaskAssignee::getSeq, true);
        WfTaskAssignee first = assigneeMapper.selectOneByQuery(wrapper);
        if (first != null && !first.getId().equals(myAssignee.getId())) {
            throw new BusinessException("依次审批模式下，还未轮到您审批");
        }
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }

    private InstanceVO toVO(WfInstance instance) {
        InstanceVO vo = new InstanceVO();
        vo.setId(instance.getId());
        vo.setTitle(instance.getTitle());
        vo.setTemplateName(instance.getTemplateName());
        vo.setBizType(instance.getBizType());
        vo.setBizId(instance.getBizId());
        vo.setApplicantId(instance.getApplicantId());
        vo.setApplicantName(instance.getApplicantName());
        vo.setProcessDefinition(instance.getProcessDefinition());
        vo.setFormData(instance.getFormData());
        vo.setSelectedApprovers(instance.getSelectedApprovers());
        vo.setParentInstanceId(instance.getParentInstanceId());
        if (instance.getTemplateId() != null) {
            WfTemplate template = templateMapper.selectOneById(instance.getTemplateId());
            if (template != null) {
                vo.setFormSchema(template.getFormSchema());
                vo.setBizDisplaySchema(template.getBizDisplaySchema());
            }
        }
        vo.setStatus(instance.getStatus().getCode());
        vo.setStatusDesc(instance.getStatus().getDesc());
        vo.setCreateTime(instance.getCreateTime());
        vo.setFinishTime(instance.getFinishTime());
        return vo;
    }

    private InstanceVO toVOWithTasks(WfInstance instance) {
        InstanceVO vo = toVO(instance);

        QueryWrapper taskWrapper = QueryWrapper.create()
                .where(WfTask::getInstanceId).eq(instance.getId())
                .orderBy(WfTask::getCreateTime, true);
        List<WfTask> tasks = taskMapper.selectListByQuery(taskWrapper);

        Map<String, WfTask> taskMap = tasks.stream()
                .collect(Collectors.toMap(WfTask::getNodeId, t -> t, (a, b) -> a));

        List<TaskVO> taskVOs = new ArrayList<>();
        
        if (instance.getProcessDefinition() != null) {
            JSONObject root = JSON.parseObject(instance.getProcessDefinition());
            // formData可能是数组格式或对象格式，需要转换
            Map<String, Object> formData = convertFormDataToMap(
                    instance.getFormData() != null ? JSON.parse(instance.getFormData()) : null);
            
            List<JSONObject> executedNodes = processEngine.findExecutedPathNodes(root, formData);
            
            for (JSONObject node : executedNodes) {
                String nodeId = node.getString("nodeId");
                String nodeName = node.getString("nodeName");
                int type = node.getIntValue("type");
                
                TaskVO taskVO = new TaskVO();
                taskVO.setNodeId(nodeId);
                taskVO.setNodeName(nodeName);
                taskVO.setNodeType(type == 1 ? NodeType.APPROVER : NodeType.SEND);
                
                WfTask task = taskMap.get(nodeId);
                if (task != null) {
                    taskVO.setId(task.getId());
                    taskVO.setSetType(task.getSetType() != null ? task.getSetType().getCode() : null);
                    taskVO.setSetTypeDesc(task.getSetType() != null ? task.getSetType().getDesc() : null);
                    taskVO.setExamineMode(task.getExamineMode() != null ? task.getExamineMode().getCode() : null);
                    taskVO.setExamineModeDesc(task.getExamineMode() != null ? task.getExamineMode().getDesc() : null);
                    taskVO.setStatus(task.getStatus().getCode());
                    taskVO.setStatusDesc(task.getStatus().getDesc());
                    taskVO.setCreateTime(task.getCreateTime());
                    taskVO.setFinishTime(task.getFinishTime());
                    
                    QueryWrapper assigneeWrapper = QueryWrapper.create()
                            .where(WfTaskAssignee::getTaskId).eq(task.getId())
                            .orderBy(WfTaskAssignee::getSeq, true);
                    List<WfTaskAssignee> assignees = assigneeMapper.selectListByQuery(assigneeWrapper);
                    List<TaskAssigneeVO> assigneeVOs = assignees.stream().map(a -> {
                        TaskAssigneeVO aVO = new TaskAssigneeVO();
                        aVO.setId(a.getId());
                        aVO.setUserId(a.getUserId());
                        aVO.setUserName(a.getUserName());
                        aVO.setSeq(a.getSeq());
                        aVO.setStatus(a.getStatus().getCode());
                        aVO.setStatusDesc(a.getStatus().getDesc());
                        aVO.setComment(a.getComment());
                        aVO.setTransferToName(a.getTransferToName());
                        aVO.setFinishTime(a.getFinishTime());
                        return aVO;
                    }).collect(Collectors.toList());
                    taskVO.setAssignees(assigneeVOs);
                } else {
                    taskVO.setStatus(-1);
                    taskVO.setStatusDesc("待处理");
                    
                    // 抄送节点：直接从nodeUserList解析抄送人
                    if (type == 2) {
                        JSONArray userList = node.getJSONArray("nodeUserList");
                        if (userList != null) {
                            List<TaskAssigneeVO> assigneeVOs = new ArrayList<>();
                            for (int i = 0; i < userList.size(); i++) {
                                JSONObject u = userList.getJSONObject(i);
                                TaskAssigneeVO aVO = new TaskAssigneeVO();
                                aVO.setUserId(u.getLong("id"));
                                aVO.setUserName(u.getString("name"));
                                aVO.setStatus(0);
                                aVO.setStatusDesc("待处理");
                                assigneeVOs.add(aVO);
                            }
                            taskVO.setAssignees(assigneeVOs);
                        }
                    } else {
                        int setType = node.getIntValue("setType");
                        taskVO.setSetType(setType);
                        taskVO.setSetTypeDesc(getSetTypeDesc(setType));
                        int examineMode = node.containsKey("examineMode") ? node.getIntValue("examineMode") : 1;
                        taskVO.setExamineMode(examineMode);
                        taskVO.setExamineModeDesc(getExamineModeDesc(examineMode));
                        
                        if (setType == 4) {
                            Map<String, List<Long>> savedSelectedApprovers = instance.getSelectedApprovers() != null 
                                    ? JSON.parseObject(instance.getSelectedApprovers(), Map.class) 
                                    : Collections.emptyMap();
                            List<Long> userIds = savedSelectedApprovers.get(nodeId);
                            if (userIds != null && !userIds.isEmpty()) {
                                List<TaskAssigneeVO> assigneeVOs = new ArrayList<>();
                                for (Long userId : userIds) {
                                    SysUser user = userMapper.selectOneById(userId);
                                    if (user != null) {
                                        TaskAssigneeVO aVO = new TaskAssigneeVO();
                                        aVO.setUserId(user.getId());
                                        aVO.setUserName(user.getNickname());
                                        aVO.setStatus(0);
                                        aVO.setStatusDesc("待处理");
                                        assigneeVOs.add(aVO);
                                    }
                                }
                                taskVO.setAssignees(assigneeVOs);
                            }
                        } else {
                            List<WfProcessEngine.AssigneeInfo> expectedAssignees = processEngine.resolveAssignees(node, instance.getApplicantId());
                            if (!expectedAssignees.isEmpty()) {
                                List<TaskAssigneeVO> assigneeVOs = expectedAssignees.stream().map(a -> {
                                    TaskAssigneeVO aVO = new TaskAssigneeVO();
                                    aVO.setUserId(a.userId());
                                    aVO.setUserName(a.userName());
                                    aVO.setStatus(0);
                                    aVO.setStatusDesc("待处理");
                                    return aVO;
                                }).collect(Collectors.toList());
                                taskVO.setAssignees(assigneeVOs);
                            }
                        }
                    }
                }
                taskVOs.add(taskVO);
            }
        }

        vo.setTasks(taskVOs);

        QueryWrapper recordWrapper = QueryWrapper.create()
                .where(WfRecord::getInstanceId).eq(instance.getId())
                .orderBy(WfRecord::getCreateTime, true);
        List<WfRecord> records = recordMapper.selectListByQuery(recordWrapper);
        List<RecordVO> recordVOs = records.stream().map(r -> {
            RecordVO rVO = new RecordVO();
            rVO.setId(r.getId());
            rVO.setNodeName(r.getNodeName());
            rVO.setApproverId(r.getApproverId());
            rVO.setApproverName(r.getApproverName());
            rVO.setAction(r.getAction());
            rVO.setActionDesc(getActionDesc(r.getAction()));
            rVO.setComment(r.getComment());
            rVO.setTransferToName(r.getTransferToName());
            rVO.setCreateTime(r.getCreateTime());
            return rVO;
        }).collect(Collectors.toList());
        vo.setRecords(recordVOs);

        return vo;
    }

    private String getActionDesc(int action) {
        return switch (action) {
            case 1 -> "通过";
            case 2 -> "拒绝";
            case 3 -> "回退";
            case 4 -> "转交";
            case 5 -> "重新发起";
            default -> "未知";
        };
    }

    private String getSetTypeDesc(int setType) {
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

    private String getExamineModeDesc(int examineMode) {
        return switch (examineMode) {
            case 1 -> "依次审批";
            case 2 -> "会签";
            case 3 -> "或签";
            case 4 -> "依次审批";
            default -> "审批";
        };
    }

    @Override
    public long getMyPendingCount() {
        Long userId = getCurrentUserId();
        // 先获取当前用户待处理的 assignee 记录
        QueryWrapper assigneeWrapper = QueryWrapper.create()
                .where(WfTaskAssignee::getUserId).eq(userId)
                .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING);
        List<WfTaskAssignee> pendingAssignees = assigneeMapper.selectListByQuery(assigneeWrapper);
        
        if (pendingAssignees.isEmpty()) {
            return 0;
        }
        
        // 获取对应的流程实例ID
        List<Long> instanceIds = pendingAssignees.stream()
                .map(WfTaskAssignee::getInstanceId)
                .distinct()
                .collect(Collectors.toList());
        
        // 只统计状态为 PENDING 的流程实例
        QueryWrapper instanceWrapper = QueryWrapper.create()
                .where(WfInstance::getId).in(instanceIds)
                .and(WfInstance::getStatus).eq(InstanceStatus.PENDING);
        return instanceMapper.selectCountByQuery(instanceWrapper);
    }

    /**
     * 业务模式发起审批时，按"模板配置字段 + 业务真实快照"后端权威补全 formData。
     *
     * <p>业务模块一旦接入 {@code WorkflowBizFieldProvider}，这里就以 bizId 拉取真实业务快照，
     * 把 bizDisplaySchema 中勾选的字段值写入 formData。好处：
     * 1) 配置字段时勾到的字段一定能存进审批单（不依赖前端传的是列表行还是详情）；
     * 2) 业务人员配置的英文 key 与目录完全一致。
     * 返回 null 表示不补全（未接入提供者 / 模板未配置字段 / 快照为空），走原有逻辑。
     */
    private Object enrichFormDataWithBizSnapshot(String bizType, Long bizId, String bizDisplaySchema, Object rawFormData) {
        if (bizId == null || bizDisplaySchema == null || bizDisplaySchema.isBlank()) {
            return null;
        }
        org.clean.common.workflow.spi.WorkflowBizFieldProvider provider = null;
        for (org.clean.common.workflow.spi.WorkflowBizFieldProvider p : bizFieldProviders) {
            if (bizType != null && bizType.equals(p.bizType())) {
                provider = p;
                break;
            }
        }
        if (provider == null) {
            return null;
        }
        Map<String, Object> snapshot = provider.loadBizSnapshot(String.valueOf(bizId));
        if (snapshot == null || snapshot.isEmpty()) {
            return null;
        }

        JSONObject schema;
        try {
            schema = JSON.parseObject(bizDisplaySchema);
        } catch (Exception e) {
            return null;
        }
        if (schema == null) {
            return null;
        }
        JSONArray sections = schema.getJSONArray("sections");
        if (sections == null || sections.isEmpty()) {
            return null;
        }

        // 以原提交内容为底（兼容历史 / 额外键），再用快照值覆盖模板中勾选的字段
        Map<String, Object> filled = new HashMap<>();
        Map<String, Object> raw = convertFormDataToMap(rawFormData);
        if (raw != null) {
            filled.putAll(raw);
        }

        boolean changed = false;
        for (Object secObj : sections) {
            JSONObject section = (JSONObject) secObj;
            JSONArray fields = section.getJSONArray("fields");
            if (fields == null) {
                continue;
            }
            for (Object fObj : fields) {
                JSONObject field = (JSONObject) fObj;
                if (field == null) {
                    continue;
                }
                String fieldKey = field.getString("field");
                if (fieldKey == null || fieldKey.isBlank()) {
                    continue;
                }
                if ("divider".equals(field.getString("type"))) {
                    continue;
                }
                if (snapshot.containsKey(fieldKey)) {
                    filled.put(fieldKey, snapshot.get(fieldKey));
                    changed = true;
                }
                // file/image 类型还需要把"附件ID字段"一并带入 formData，供详情页渲染下载；
                // 以业务快照为准（行数据里旧的附件ID会被覆盖），快照没有才保留原值
                String fileIdField = field.getString("fileIdField");
                if (fileIdField != null && !fileIdField.isBlank() && snapshot.containsKey(fileIdField)) {
                    filled.put(fileIdField, snapshot.get(fileIdField));
                }
            }
        }
        return changed ? filled : null;
    }

    /**
     * 将formData转换为Map格式
     * formData统一为{field: value}格式
     */
    private Map<String, Object> convertFormDataToMap(Object formData) {
        if (formData == null) {
            return Collections.emptyMap();
        }
        
        if (formData instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) formData;
            return map;
        }
        
        // 如果是字符串，解析JSON
        if (formData instanceof String) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = JSON.parseObject((String) formData, Map.class);
                return map != null ? map : Collections.emptyMap();
            } catch (Exception e) {
                return Collections.emptyMap();
            }
        }
        
        return Collections.emptyMap();
    }

    @Override
    public void urge(Long instanceId) {
        SessionUser currentUser = AuthContextHolder.getUser();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }
        WfInstance instance = instanceMapper.selectOneById(instanceId);
        if (instance == null) {
            throw new BusinessException("流程实例不存在");
        }
        if (!instance.getApplicantId().equals(currentUser.getUserId())) {
            throw new BusinessException("只有申请人可以催办");
        }
        if (instance.getStatus() != InstanceStatus.PENDING) {
            throw new BusinessException("该流程已结束，无需催办");
        }
        // 限频：同一实例 1 小时只能催办一次
        Boolean first = stringRedisTemplate.opsForValue()
                .setIfAbsent("wf:urge:" + instanceId, "1", Duration.ofHours(1));
        if (Boolean.FALSE.equals(first)) {
            throw new BusinessException("已催办过，请 1 小时后再试");
        }
        WfTask currentTask = processEngine.getCurrentPendingTask(instanceId);
        if (currentTask == null) {
            throw new BusinessException("当前没有待处理的审批任务");
        }
        List<Long> assigneeIds = assigneeMapper.selectListByQuery(QueryWrapper.create()
                        .where(WfTaskAssignee::getTaskId).eq(currentTask.getId())
                        .and(WfTaskAssignee::getStatus).eq(AssigneeStatus.PENDING))
                .stream().map(WfTaskAssignee::getUserId).filter(Objects::nonNull).distinct().toList();
        if (assigneeIds.isEmpty()) {
            throw new BusinessException("当前没有待处理的审批人");
        }
        messageService.sendToUsers(assigneeIds,
                "审批催办提醒",
                "申请人「" + currentUser.getNickname() + "」催办：《" + instance.getTitle() + "》请尽快处理。");
        log.info("催办已发送：instanceId={}, 通知人数={}", instanceId, assigneeIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoProcessOverdueTask(Long taskId) {
        WfTask task = taskMapper.selectOneById(taskId);
        if (task == null || task.getStatus() != TaskStatus.PENDING) {
            return;
        }
        WfInstance instance = instanceMapper.selectOneById(task.getInstanceId());
        if (instance == null || instance.getStatus() != InstanceStatus.PENDING) {
            return;
        }
        // 行锁防并发（与人工审批同一把锁）
        task = taskMapper.selectOneByQuery(QueryWrapper.create()
                .where(WfTask::getId).eq(task.getId())
                .and(WfTask::getStatus).eq(TaskStatus.PENDING)
                .forUpdate());
        if (task == null) {
            return;
        }
        instance = instanceMapper.selectOneByQuery(QueryWrapper.create()
                .where(WfInstance::getId).eq(instance.getId())
                .forUpdate());
        if (instance == null || instance.getStatus() != InstanceStatus.PENDING
                || instance.getProcessDefinition() == null || instance.getProcessDefinition().isBlank()) {
            return;
        }

        // 读取发起时快照的节点超时配置（termAuto/term/termMode，由流程设计器写入）
        JSONObject node = processEngine.findNodeById(
                JSON.parseObject(instance.getProcessDefinition()), task.getNodeId());
        if (node == null || !Boolean.TRUE.equals(node.getBoolean("termAuto")) || node.getIntValue("term") <= 0) {
            return; // 节点未启用超时自动处理
        }
        int termHours = node.getIntValue("term");
        boolean autoPass = node.getIntValue("termMode") != 1;

        List<WfTaskAssignee> assignees = assigneeMapper.selectListByQuery(QueryWrapper.create()
                .where(WfTaskAssignee::getTaskId).eq(task.getId())
                .forUpdate());
        List<WfTaskAssignee> pending = assignees.stream()
                .filter(a -> a.getStatus() == AssigneeStatus.PENDING).toList();
        if (pending.isEmpty()) {
            return;
        }

        // 到期基准：会签/或签按任务创建时间；依次会签按上一个审批完成时间（逐人计时）
        LocalDateTime base = task.getCreateTime();
        if (task.getExamineMode() == ExamineMode.SEQUENTIAL) {
            base = assignees.stream()
                    .filter(a -> a.getStatus() == AssigneeStatus.APPROVED)
                    .map(WfTaskAssignee::getFinishTime)
                    .filter(Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .orElse(task.getCreateTime());
        }
        if (LocalDateTime.now().isBefore(base.plusHours(termHours))) {
            return; // 尚未到期
        }

        if (autoPass) {
            // 依次会签仅自动通过当前顺位；会签/或签全部通过
            List<WfTaskAssignee> targets = (task.getExamineMode() == ExamineMode.SEQUENTIAL)
                    ? pending.stream().min(Comparator.comparing(WfTaskAssignee::getSeq)).map(List::of).orElse(List.of())
                    : pending;
            for (WfTaskAssignee a : targets) {
                createRecord(instance, task, a, 1, "超时自动通过", null, null);
                a.setStatus(AssigneeStatus.APPROVED);
                a.setComment("超时自动通过");
                a.setFinishTime(LocalDateTime.now());
                assigneeMapper.update(a);
            }
            log.info("超时自动通过：instanceId={}, 节点={}, 人数={}", instance.getId(), task.getNodeName(), targets.size());
        } else {
            for (WfTaskAssignee a : pending) {
                createRecord(instance, task, a, 2, "超时自动拒绝", null, null);
                a.setStatus(AssigneeStatus.REJECTED);
                a.setComment("超时自动拒绝");
                a.setFinishTime(LocalDateTime.now());
                assigneeMapper.update(a);
            }
            log.info("超时自动拒绝：instanceId={}, 节点={}", instance.getId(), task.getNodeName());
        }

        Boolean completion = processEngine.checkTaskCompletion(task);
        if (completion == null) {
            return; // 依次会签推进到下一位，等待其超时或审批
        }
        if (completion) {
            task.setStatus(TaskStatus.COMPLETED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);
            advanceAfterTaskCompleted(instance, task);
        } else {
            task.setStatus(TaskStatus.REJECTED);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.update(task);
            instance.setStatus(InstanceStatus.REJECTED);
            instance.setFinishTime(LocalDateTime.now());
            instanceMapper.update(instance);
            eventPublisher.publishEvent(new ApprovalCompleteEvent(this, instance.getId(),
                    instance.getBizType(), instance.getBizId(), InstanceStatus.REJECTED, instance.getTenantId()));
        }
    }
}
