package org.clean.system.workflow.service;

import org.clean.system.workflow.service.WfProcessEngine.AssigneeInfo;

import java.util.List;

/**
 * 组织架构服务 - 用于查找主管等
 */
public interface OrgStructureService {

    /**
     * 获取用户的部门ID
     * @param userId 用户ID
     * @return 部门ID（优先返回默认部门）
     */
    Long getUserDeptId(Long userId);

    /**
     * 获取部门的主管
     * @param deptId 部门ID
     * @return 主管信息（userId, userName）
     */
    AssigneeInfo getDeptLeader(Long deptId);

    /**
     * 获取用户的直接主管（用户所在部门的主管）
     * @param userId 用户ID
     * @return 主管信息
     */
    AssigneeInfo getDirectLeader(Long userId);

    /**
     * 获取用户的第N级主管
     * @param userId 用户ID
     * @param level 级别（1=直接主管，2=主管的主管...）
     * @return 主管信息
     */
    AssigneeInfo getNthLevelLeader(Long userId, int level);

    /**
     * 获取连续多级主管列表
     * @param userId 用户ID
     * @param maxLevel 最大级别（0表示直到顶级）
     * @return 主管列表（从直接主管开始）
     */
    List<AssigneeInfo> getMultiLevelLeaders(Long userId, int maxLevel);
}
