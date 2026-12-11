package org.clean.system.user.service;

import org.clean.system.dept.entity.SysDept;

import java.util.List;

/**
 * 用户部门切换服务接口
 * 职责：专门处理用户部门相关的查询和切换操作
 */
public interface UserDeptSwitchService {

    /**
     * 获取用户所属部门列表
     * @param userId 用户ID
     * @return 部门列表
     */
    List<SysDept> getUserDepts(Long userId);

    /**
     * 切换用户当前部门
     * @param userId 用户ID
     * @param deptId 目标部门ID
     */
    void switchUserDept(Long userId, Long deptId);
}