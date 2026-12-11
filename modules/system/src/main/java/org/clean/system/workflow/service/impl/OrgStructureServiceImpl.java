package org.clean.system.workflow.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.clean.system.workflow.service.OrgStructureService;
import org.clean.system.workflow.service.WfProcessEngine.AssigneeInfo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrgStructureServiceImpl implements OrgStructureService {

    private final SysUserDeptMapper userDeptMapper;
    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    @Override
    public Long getUserDeptId(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysUserDept::getUserId).eq(userId)
                .orderBy(SysUserDept::getIsDefault, false);
        SysUserDept userDept = userDeptMapper.selectOneByQuery(wrapper);
        if (userDept == null) {
            log.warn("用户[{}]未关联任何部门", userId);
            return null;
        }
        return userDept.getDeptId();
    }

    @Override
    public AssigneeInfo getDeptLeader(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectOneById(deptId);
        if (dept == null) {
            log.warn("部门[{}]不存在", deptId);
            return null;
        }
        Long leaderId = dept.getLeaderId();
        if (leaderId == null) {
            log.warn("部门[{}]未设置主管", dept.getDeptName());
            return null;
        }
        SysUser leader = userMapper.selectOneById(leaderId);
        if (leader == null) {
            log.warn("部门主管[{}]不存在", leaderId);
            return null;
        }
        return new AssigneeInfo(leader.getId(), leader.getNickname());
    }

    @Override
    public AssigneeInfo getDirectLeader(Long userId) {
        Long deptId = getUserDeptId(userId);
        if (deptId == null) {
            return null;
        }
        return getDeptLeader(deptId);
    }

    @Override
    public AssigneeInfo getNthLevelLeader(Long userId, int level) {
        if (level < 1) {
            return null;
        }
        List<AssigneeInfo> leaders = getMultiLevelLeaders(userId, level);
        if (leaders.size() >= level) {
            return leaders.get(level - 1);
        }
        return null;
    }

    @Override
    public List<AssigneeInfo> getMultiLevelLeaders(Long userId, int maxLevel) {
        List<AssigneeInfo> result = new ArrayList<>();
        
        Long currentDeptId = getUserDeptId(userId);
        if (currentDeptId == null) {
            return result;
        }
        
        int currentLevel = 0;
        int maxSearchLevel = maxLevel > 0 ? maxLevel : 100;
        
        while (currentDeptId != null && currentLevel < maxSearchLevel) {
            SysDept dept = deptMapper.selectOneById(currentDeptId);
            if (dept == null) {
                break;
            }
            
            AssigneeInfo leader = getDeptLeader(currentDeptId);
            if (leader != null) {
                if (!isUserInChain(leader.userId(), result)) {
                    result.add(leader);
                    currentLevel++;
                }
            }
            
            Long parentDeptId = dept.getParentId();
            if (parentDeptId == null || parentDeptId.equals(0L) || parentDeptId.equals(currentDeptId)) {
                break;
            }
            currentDeptId = parentDeptId;
        }
        
        return result;
    }

    private boolean isUserInChain(Long userId, List<AssigneeInfo> chain) {
        return chain.stream().anyMatch(a -> a.userId().equals(userId));
    }
}
