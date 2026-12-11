package org.clean.system.userDeptRole.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.utils.ExceptionUtil;
import com.mybatisflex.core.query.QueryWrapper;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.role.entity.SysRole;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDeptRole.dto.UserDeptRoleDTO;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;
import org.clean.system.userDeptRole.mapper.SysUserDeptRoleMapper;
import org.clean.system.userDeptRole.vo.UserDeptRoleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SysUserDeptRoleService {

    private final SysUserDeptRoleMapper userDeptRoleMapper;
    private final SysUserMapper userMapper;

    public List<Long> getRoleIdsByUserAndDept(Long userId, Long deptId) {
        if (userId == null || deptId == null) {
            return new ArrayList<>();
        }
        return userDeptRoleMapper.listRoleIdsByUserAndDept(userId, deptId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToUserInDept(Long userId, Long deptId, List<Long> roleIds) {
        if (userId == null || deptId == null) {
            throw new IllegalArgumentException("用户ID和部门ID不能为空");
        }

        SysUserDeptRole.create()
                .where(SysUserDeptRole::getUserId).eq(userId)
                .and(SysUserDeptRole::getDeptId).eq(deptId)
                .remove();

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserDeptRole userDeptRole = SysUserDeptRole.create()
                        .setCreateTime(LocalDateTime.now())
                        .setCreateBy(AuthContextHolder.getUser().getUserId())
                        .setUserId(userId)
                        .setDeptId(deptId)
                        .setRoleId(roleId);
                userDeptRoleMapper.insert(userDeptRole);
            }
        }

        log.info("为用户[{}]在部门[{}]分配角色: {}", userId, deptId, roleIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeByUserAndDept(Long userId, Long deptId) {
        SysUserDeptRole.create()
                .where(SysUserDeptRole::getUserId).eq(userId)
                .and(SysUserDeptRole::getDeptId).eq(deptId)
                .remove();
        log.info("移除用户[{}]在部门[{}]的所有角色", userId, deptId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeByUser(Long userId) {
        SysUserDeptRole.create()
                .where(SysUserDeptRole::getUserId).eq(userId)
                .remove();
        log.info("移除用户[{}]的所有部门角色关联", userId);
    }

    // ==================== 用户-部门角色 查询/配置 ====================

    /**
     * 获取部门下的用户列表及其角色配置
     */
    public List<UserDeptRoleVO> listUsersByDept(Long deptId) {
        if (deptId == null) {
            return new ArrayList<>();
        }

        List<SysUserDept> userDepts = SysUserDept.create()
                .where(SysUserDept::getDeptId).eq(deptId)
                .list();

        if (userDepts.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> userIds = userDepts.stream()
                .map(SysUserDept::getUserId)
                .distinct()
                .toList();

        List<SysUser> users = userMapper.selectListByQuery(
                QueryWrapper.create().where(SysUser::getId).in(userIds));

        Map<Long, SysUser> userMap = users.stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));

        SysDept dept = SysDept.create().select(SysDept::getId, SysDept::getDeptName)
                .where(SysDept::getId).eq(deptId).one();

        List<UserDeptRoleVO> result = new ArrayList<>();
        for (Long userId : userIds) {
            SysUser user = userMap.get(userId);
            if (user == null) {
                continue;
            }

            UserDeptRoleVO vo = new UserDeptRoleVO();
            vo.setUserId(userId);
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setDeptId(deptId);
            vo.setDeptName(dept != null ? dept.getDeptName() : "");
            fillRoleConfig(vo, userId, deptId);

            result.add(vo);
        }
        return result;
    }

    /**
     * 批量获取用户在部门下的角色配置
     */
    public List<UserDeptRoleVO> listUserRoleConfigs(List<Long> userIds, Long deptId) {
        if (userIds == null || userIds.isEmpty() || deptId == null) {
            return new ArrayList<>();
        }

        List<UserDeptRoleVO> result = new ArrayList<>();
        for (Long userId : userIds) {
            UserDeptRoleVO vo = new UserDeptRoleVO();
            vo.setUserId(userId);
            vo.setDeptId(deptId);
            fillRoleConfig(vo, userId, deptId);
            result.add(vo);
        }
        return result;
    }

    /**
     * 保存单个用户部门角色配置（校验用户确属该部门）
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveUserDeptRole(UserDeptRoleDTO dto) {
        if (dto.getUserId() == null || dto.getDeptId() == null) {
            throw ExceptionUtil.bizException("用户ID和部门ID不能为空");
        }

        SysUserDept userDept = SysUserDept.create()
                .where(SysUserDept::getUserId).eq(dto.getUserId())
                .and(SysUserDept::getDeptId).eq(dto.getDeptId())
                .one();

        if (userDept == null) {
            throw ExceptionUtil.bizException("该用户不属于此部门");
        }

        assignRolesToUserInDept(dto.getUserId(), dto.getDeptId(), dto.getRoleIds());
    }

    /**
     * 批量保存用户部门角色配置
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveUserDeptRoles(List<UserDeptRoleDTO> dtoList) {
        for (UserDeptRoleDTO dto : dtoList) {
            if (dto.getUserId() != null && dto.getDeptId() != null) {
                assignRolesToUserInDept(dto.getUserId(), dto.getDeptId(), dto.getRoleIds());
            }
        }
    }

    /**
     * 填充用户在某部门下已配置的角色ID与角色名称
     */
    private void fillRoleConfig(UserDeptRoleVO vo, Long userId, Long deptId) {
        List<Long> roleIds = getRoleIdsByUserAndDept(userId, deptId);
        vo.setRoleIds(roleIds);
        if (!roleIds.isEmpty()) {
            List<SysRole> roles = SysRole.create()
                    .where(SysRole::getId).in(roleIds)
                    .list();
            vo.setRoleNames(roles.stream().map(SysRole::getRoleName).toList());
        }
    }
}
