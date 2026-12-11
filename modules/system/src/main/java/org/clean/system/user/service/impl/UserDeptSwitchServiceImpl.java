package org.clean.system.user.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.enums.DeptStatusEnum;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.service.UserDeptSwitchService;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户部门切换服务实现
 * 职责：实现用户部门相关的查询和切换操作
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserDeptSwitchServiceImpl implements UserDeptSwitchService {

    private final SysUserMapper sysUserMapper;
    private final SysUserDeptMapper sysUserDeptMapper;
    private final SysDeptMapper sysDeptMapper;

    @Override
    public List<SysDept> getUserDepts(Long userId) {
        // 查询用户关联的所有部门
        List<SysUserDept> userDepts = sysUserDeptMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserDept::getUserId, userId)
        );
            
        if (CollectionUtils.isEmpty(userDepts)) {
            return new ArrayList<>();
        }
        // 获取部门ID列表
        List<Long> deptIds = userDepts.stream()
                .map(SysUserDept::getDeptId)
                .toList();
        // 查询部门详细信息
        return SysDept.create()
                .select(SysDept::getId, SysDept::getDeptName, SysDept::getDeptCode)
                .where(SysDept::getId).in(deptIds)
                .where(SysDept::getStatus).eq(DeptStatusEnum.ENABLE.getCode()) // 只查询启用的部门
                .orderBy(SysDept::getSort, true)
                .list();
    }
        
    /**
     * 获取用户的默认部门ID
     */
    public Long getUserDefaultDeptId(Long userId) {
        SysUserDept defaultUserDept = sysUserDeptMapper.selectOneByQuery(
                QueryWrapper.create()
                        .eq(SysUserDept::getUserId, userId)
                        .eq(SysUserDept::getIsDefault, 1)
        );
            
        if (defaultUserDept != null) {
            // 验证部门是否有效
            SysDept dept = sysDeptMapper.selectOneById(defaultUserDept.getDeptId());
            if (dept != null && dept.getStatus() == DeptStatusEnum.ENABLE) {
                return dept.getId();
            }
        }
            
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void switchUserDept(Long userId, Long deptId) {
        // 验证用户是否存在
        SysUser user = sysUserMapper.selectOneById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证部门是否存在且启用
        SysDept dept = sysDeptMapper.selectOneById(deptId);
        if (dept == null || dept.getStatus().getCode() != 1) {
            throw new BusinessException("部门不存在或已被禁用");
        }

        // 验证用户是否属于该部门
        SysUserDept userDept = sysUserDeptMapper.selectOneByQuery(
                QueryWrapper.create()
                        .eq(SysUserDept::getUserId, userId)
                        .eq(SysUserDept::getDeptId, deptId)
        );

        if (userDept == null) {
            throw new BusinessException("您不属于该部门，无法切换");
        }

        // 更新默认部门标记
        updateDefaultDeptFlag(userId, deptId);
        
        // 更新Session中的部门信息
        updateSessionDept(userId, deptId);

        log.info("用户[ID:{}]成功切换到部门[ID:{}]", userId, deptId);
    }
        
    /**
     * 更新用户的默认部门标记
     */
    private void updateDefaultDeptFlag(Long userId, Long deptId) {
        // 将该用户的所有部门关联记录的is_default设为0
        sysUserDeptMapper.updateByQuery(
                SysUserDept.create().setIsDefault(0),
                QueryWrapper.create()
                        .eq(SysUserDept::getUserId, userId)
        );
            
        // 将目标部门的is_default设为1
        sysUserDeptMapper.updateByQuery(
                SysUserDept.create().setIsDefault(1),
                QueryWrapper.create()
                        .eq(SysUserDept::getUserId, userId)
                        .eq(SysUserDept::getDeptId, deptId)
        );
    }
        
    /**
     * 更新Session中的部门信息
     */
    private void updateSessionDept(Long userId, Long deptId) {
        // 获取当前Session用户信息
        SessionUser sessionUser = AuthContextHolder.getUser(String.valueOf(userId));
        if (sessionUser != null) {
            sessionUser.setDeptId(deptId);
            // 重新保存到Session
            SaSession session = StpUtil.getSessionByLoginId(String.valueOf(userId));
            session.set("session_user", sessionUser);
        }
    }
}