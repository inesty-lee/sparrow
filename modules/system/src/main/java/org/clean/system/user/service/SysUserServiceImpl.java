package org.clean.system.user.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.PasswordPolicy;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.auth.service.LoginAttemptService;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.post.entity.SysPost;
import org.clean.system.post.mapper.SysPostMapper;
import org.clean.system.role.entity.SysRole;
import org.clean.system.role.mapper.SysRoleMapper;
import org.clean.system.user.dto.InviteUserDTO;
import org.clean.system.user.dto.UserModifyDTO;
import org.clean.system.user.dto.UserSaveDTO;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.query.UserPageQuery;
import org.clean.system.user.vo.UserVO;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.clean.system.userDeptRole.entity.SysUserDeptRole;
import org.clean.system.userDeptRole.mapper.SysUserDeptRoleMapper;
import org.clean.system.userPost.entity.SysUserPost;
import org.clean.system.userPost.mapper.SysUserPostMapper;
import org.clean.system.userRole.entity.SysUserRole;
import org.clean.system.userRole.mapper.SysUserRoleMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysUserDeptMapper sysUserDeptMapper;
    private final SysUserDeptRoleMapper sysUserDeptRoleMapper;
    private final SysUserPostMapper sysUserPostMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysPostMapper sysPostMapper;
    private final UserMembershipService userMembershipService;
    private final LoginAttemptService loginAttemptService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Page<UserVO> pageUser(Page<SysUser> userPage, UserPageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        
        // 构建查询条件
        if (StringUtils.isNotBlank(query.getUsername())) {
            queryWrapper.and(SysUser::getUsername).like(query.getUsername());
        }
        if (StringUtils.isNotBlank(query.getPhone())) {
            queryWrapper.and(SysUser::getPhone).like(query.getPhone());
        }
        if (StringUtils.isNotBlank(query.getEmail())) {
            queryWrapper.and(SysUser::getEmail).like(query.getEmail());
        }
        if (StringUtils.isNotBlank(query.getNickname())) {
            queryWrapper.and(SysUser::getNickname).like(query.getNickname());
        }
        if (StringUtils.isNotBlank(query.getRealName())) {
            queryWrapper.and(SysUser::getRealName).like(query.getRealName());
        }
        if (query.getState() != null) {
            queryWrapper.and(SysUser::getState).eq(query.getState());
        }
        // 管理后台默认不展示 C 端消费者账号；需要时显式传 userCategory=C
        if (StringUtils.isNotBlank(query.getUserCategory())) {
            UserCategoryEnum category = UserCategoryEnum.fromCode(query.getUserCategory());
            if (category != null) {
                queryWrapper.and(SysUser::getUserCategory).eq(category);
            }
        } else {
            queryWrapper.and(SysUser::getUserCategory).ne(UserCategoryEnum.C);
        }
        if (query.getDeptId() != null) {
            // 通过关联表查询属于该部门的用户ID
            List<SysUserDept> userDepts = sysUserDeptMapper.selectListByQuery(
                    QueryWrapper.create().eq(SysUserDept::getDeptId, query.getDeptId())
            );
            if (!CollectionUtils.isEmpty(userDepts)) {
                List<Long> userIds = userDepts.stream().map(SysUserDept::getUserId).collect(Collectors.toList());
                queryWrapper.and(SysUser::getId).in(userIds);
            } else {
                // 没有用户属于该部门，返回空结果
                queryWrapper.and(SysUser::getId).eq(-1L);
            }
        }

        // 平台统一账号：B 端管理员只能看到当前商家的成员；平台账号不限制
        List<Long> accessibleUserIds = userMembershipService.getAccessibleUserIds();
        if (accessibleUserIds != null) {
            if (accessibleUserIds.isEmpty()) {
                queryWrapper.and(SysUser::getId).eq(-1L);
            } else {
                queryWrapper.and(SysUser::getId).in(accessibleUserIds);
            }
        }
        
        queryWrapper.orderBy(SysUser::getCreateTime, false);
        
        Page<SysUser> page = sysUserMapper.paginate(userPage, queryWrapper);
        
        // 转换为VO（批量查询优化）
        Page<UserVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalPage(page.getTotalPage());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(convertToVOList(page.getRecords()));
        
        return voPage;
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUser(UserSaveDTO dto) {
        // 校验用户名唯一性
        if (checkUsernameExists(dto.getUsername(), null)) {
            throw new BusinessException("用户名已存在");
        }
        // 校验手机号唯一性
        if (StringUtils.isNotBlank(dto.getPhone()) && checkPhoneExists(dto.getPhone(), null)) {
            throw new BusinessException("手机号已存在");
        }
        // 校验邮箱唯一性
        if (StringUtils.isNotBlank(dto.getEmail()) && checkEmailExists(dto.getEmail(), null)) {
            throw new BusinessException("邮箱已存在");
        }

        SysUser user = BeanExUtils.convert(dto, SysUser.class);
        // 空字符串归一为 NULL，避免唯一索引冲突
        if (StringUtils.isBlank(user.getPhone())) {
            user.setPhone(null);
        }
        if (StringUtils.isBlank(user.getEmail())) {
            user.setEmail(null);
        }
        // 密码加密
        PasswordPolicy.validate(dto.getPassword());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 管理后台只能创建平台/B端账号，C端由移动端/微信自动注册
        if (user.getUserCategory() == null) {
            user.setUserCategory(UserCategoryEnum.B);
        }
        if (user.getUserCategory() == UserCategoryEnum.C) {
            throw new BusinessException("管理后台不能创建C端账号");
        }
        if (user.getUserCategory() == UserCategoryEnum.PLATFORM && !userMembershipService.isPlatformOperator()) {
            throw new BusinessException("只有平台账号可以创建平台账号");
        }
        if (user.getUserCategory() == UserCategoryEnum.B && CollectionUtils.isEmpty(dto.getDeptIds())) {
            throw new BusinessException("B端用户必须关联部门");
        }
        userMembershipService.validateDeptScope(dto.getDeptIds());
        if (user.getTenantId() == null) {
            user.setTenantId(user.getUserCategory() == UserCategoryEnum.PLATFORM
                    ? TenantContextHolder.DEFAULT_TENANT_ID
                    : TenantContextHolder.getTenantIdOrDefault());
        }
        // 默认启用
        if (user.getState() == null) {
            user.setState(SysUserStateEnum.ENABLE);
        }
        sysUserMapper.insert(user);
        
        // 保存用户角色关联
        saveUserRoles(user.getId(), dto.getRoleIds());
        // 保存用户部门关联
        saveUserDepts(user.getId(), dto.getDeptIds());
        // 保存用户岗位关联
        saveUserPosts(user.getId(), dto.getPostIds());
        // 根据部门同步商家成员关系
        userMembershipService.syncMemberships(user.getId(), dto.getDeptIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserModifyDTO dto) {
        SysUser existUser = sysUserMapper.selectOneById(dto.getId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(dto.getId());
        
        // 校验用户名唯一性
        if (StringUtils.isNotBlank(dto.getUsername()) && checkUsernameExists(dto.getUsername(), dto.getId())) {
            throw new BusinessException("用户名已存在");
        }
        // 校验手机号唯一性
        if (StringUtils.isNotBlank(dto.getPhone()) && checkPhoneExists(dto.getPhone(), dto.getId())) {
            throw new BusinessException("手机号已存在");
        }
        // 校验邮箱唯一性
        if (StringUtils.isNotBlank(dto.getEmail()) && checkEmailExists(dto.getEmail(), dto.getId())) {
            throw new BusinessException("邮箱已存在");
        }

        if (dto.getUserCategory() == UserCategoryEnum.C) {
            throw new BusinessException("管理后台不能将账号改为C端账号");
        }
        if (dto.getUserCategory() == UserCategoryEnum.PLATFORM && !userMembershipService.isPlatformOperator()) {
            throw new BusinessException("只有平台账号可以设置平台账号类型");
        }
        UserCategoryEnum effectiveCategory = dto.getUserCategory() != null
                ? dto.getUserCategory() : existUser.getUserCategory();
        if (effectiveCategory == UserCategoryEnum.C) {
            if (!CollectionUtils.isEmpty(dto.getDeptIds())
                    || !CollectionUtils.isEmpty(dto.getPostIds())
                    || !CollectionUtils.isEmpty(dto.getRoleIds())) {
                throw new BusinessException("C端用户不能关联部门、岗位或角色");
            }
            // C 端用户不参与 B 端组织体系
            dto.setDeptIds(null);
            dto.setPostIds(null);
            dto.setRoleIds(null);
        }
        if (effectiveCategory == UserCategoryEnum.B
                && dto.getDeptIds() != null && dto.getDeptIds().isEmpty()) {
            throw new BusinessException("B端用户必须关联部门");
        }
        userMembershipService.validateDeptScope(dto.getDeptIds());
        BeanExUtils.convert(dto, existUser);
        // 空字符串归一为 NULL，避免唯一索引冲突
        if (StringUtils.isBlank(existUser.getPhone())) {
            existUser.setPhone(null);
        }
        if (StringUtils.isBlank(existUser.getEmail())) {
            existUser.setEmail(null);
        }
        if (StringUtils.isBlank(existUser.getUsername())
                && existUser.getUserCategory() != UserCategoryEnum.C) {
            throw new BusinessException("用户名不能为空");
        }
        if (StringUtils.isBlank(existUser.getUsername())) {
            existUser.setUsername(null);
        }
        existUser.updateById();
        // 更新用户角色关联
        if (dto.getRoleIds() != null) {
            sysUserRoleMapper.deleteByQuery(
                    QueryWrapper.create().eq(SysUserRole::getUserId, dto.getId())
            );
            saveUserRoles(dto.getId(), dto.getRoleIds());
        }
        // 更新用户部门关联
        if (dto.getDeptIds() != null) {
            sysUserDeptMapper.deleteByQuery(
                    QueryWrapper.create().eq(SysUserDept::getUserId, dto.getId())
            );
            saveUserDepts(dto.getId(), dto.getDeptIds());
            // 部门变化后同步商家成员关系
            userMembershipService.syncMemberships(dto.getId(), dto.getDeptIds());
        }
        // 更新用户岗位关联
        if (dto.getPostIds() != null) {
            sysUserPostMapper.deleteByQuery(
                    QueryWrapper.create().eq(SysUserPost::getUserId, dto.getId())
            );
            saveUserPosts(dto.getId(), dto.getPostIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        // 释放全局唯一字段，避免逻辑删除后用户名/手机号无法复用
        sysUserMapper.releaseUniqueFields(id);
        // 删除用户
        sysUserMapper.deleteById(id);
        // 删除用户角色关联
        sysUserRoleMapper.deleteByQuery(
                QueryWrapper.create().eq(SysUserRole::getUserId, id)
        );
        // 删除用户部门关联
        sysUserDeptMapper.deleteByQuery(
                QueryWrapper.create().eq(SysUserDept::getUserId, id)
        );
        // 删除用户岗位关联
        sysUserPostMapper.deleteByQuery(
                QueryWrapper.create().eq(SysUserPost::getUserId, id)
        );
        // 删除部门级角色关联
        sysUserDeptRoleMapper.deleteByQuery(
                QueryWrapper.create().eq(SysUserDeptRole::getUserId, id)
        );
        // 删除商家成员关系、第三方绑定及C端档案
        userMembershipService.removeAllForUser(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        PasswordPolicy.validate(newPassword);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.updateById();
        // 管理员重置密码后解除登录锁定
        loginAttemptService.recordSuccess(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        PasswordPolicy.validate(newPassword);

        loginAttemptService.recordSuccess(user);
        // 定向更新，避免局部实体触发乐观锁校验
        UpdateChain.of(SysUser.class)
                .set(SysUser::getPassword, passwordEncoder.encode(newPassword))
                .where(SysUser::getId).eq(id)
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        user.setState(state == 1 ? SysUserStateEnum.ENABLE : SysUserStateEnum.DISABLE);
        user.updateById();
    }

    @Override
    public void unlockUser(Long id) {
        SysUser user = sysUserMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        assertManageable(id);
        loginAttemptService.unlock(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteUser(InviteUserDTO dto) {
        // 平台统一账号：按手机号定位已有账号，避免重复建号
        SysUser user = sysUserMapper.selectOneByQuery(
                QueryWrapper.create().eq(SysUser::getPhone, dto.getPhone()));
        if (user == null) {
            throw new BusinessException("该手机号尚未注册，请先创建账号");
        }
        if (user.getUserCategory() == UserCategoryEnum.C) {
            throw new BusinessException("C端账号不能加入商家");
        }
        if (user.getUserCategory() == UserCategoryEnum.PLATFORM) {
            throw new BusinessException("平台账号无需加入商家");
        }
        // 部门决定归属商家，同时校验不能跨租户
        userMembershipService.validateDeptScope(dto.getDeptIds());
        Long tenantId = userMembershipService.resolveDeptTenant(dto.getDeptIds());
        if (userMembershipService.hasMembership(user.getId(), tenantId)) {
            throw new BusinessException("该账号已加入当前商家");
        }
        userMembershipService.addMembership(user.getId(), tenantId);
        bindRelations(user.getId(), dto);
        log.info("邀请账号加入商家: userId={}, tenantId={}", user.getId(), tenantId);
    }

    /**
     * 绑定角色/部门/岗位，已存在的关系跳过，避免重复插入
     */
    private void bindRelations(Long userId, InviteUserDTO dto) {
        if (!CollectionUtils.isEmpty(dto.getRoleIds())) {
            Set<Long> exists = sysUserRoleMapper.selectListByQuery(
                            QueryWrapper.create().eq(SysUserRole::getUserId, userId))
                    .stream().map(SysUserRole::getRoleId).collect(Collectors.toSet());
            dto.getRoleIds().stream()
                    .filter(roleId -> !exists.contains(roleId))
                    .map(roleId -> SysUserRole.create().setUserId(userId).setRoleId(roleId))
                    .forEach(sysUserRoleMapper::insert);
        }
        if (!CollectionUtils.isEmpty(dto.getDeptIds())) {
            Set<Long> exists = sysUserDeptMapper.selectListByQuery(
                            QueryWrapper.create().eq(SysUserDept::getUserId, userId))
                    .stream().map(SysUserDept::getDeptId).collect(Collectors.toSet());
            dto.getDeptIds().stream()
                    .filter(deptId -> !exists.contains(deptId))
                    .map(deptId -> SysUserDept.create().setUserId(userId).setDeptId(deptId).setIsDefault(0))
                    .forEach(sysUserDeptMapper::insert);
        }
        if (!CollectionUtils.isEmpty(dto.getPostIds())) {
            Set<Long> exists = sysUserPostMapper.selectListByQuery(
                            QueryWrapper.create().eq(SysUserPost::getUserId, userId))
                    .stream().map(SysUserPost::getPostId).collect(Collectors.toSet());
            dto.getPostIds().stream()
                    .filter(postId -> !exists.contains(postId))
                    .map(postId -> SysUserPost.create().setUserId(userId).setPostId(postId))
                    .forEach(sysUserPostMapper::insert);
        }
    }

    @Override
    public boolean checkUsernameExists(String username, Long excludeId) {
        if (StringUtils.isBlank(username)) {
            return false;
        }
        QueryWrapper query = QueryWrapper.create()
                .eq(SysUser::getUsername, username);
        if (excludeId != null) {
            query.ne(SysUser::getId, excludeId);
        }
        return sysUserMapper.selectCountByQuery(query) > 0;
    }

    @Override
    public boolean checkPhoneExists(String phone, Long excludeId) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        QueryWrapper query = QueryWrapper.create()
                .eq(SysUser::getPhone, phone);
        if (excludeId != null) {
            query.ne(SysUser::getId, excludeId);
        }
        return sysUserMapper.selectCountByQuery(query) > 0;
    }

    @Override
    public boolean checkEmailExists(String email, Long excludeId) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        QueryWrapper query = QueryWrapper.create()
                .eq(SysUser::getEmail, email);
        if (excludeId != null) {
            query.ne(SysUser::getId, excludeId);
        }
        return sysUserMapper.selectCountByQuery(query) > 0;
    }

    /**
     * 保存用户角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        List<SysUserRole> userRoles = roleIds.stream()
                .map(roleId -> SysUserRole.create().setUserId(userId).setRoleId(roleId))
                .collect(Collectors.toList());
        for (SysUserRole userRole : userRoles) {
            sysUserRoleMapper.insert(userRole);
        }
    }

    /**
     * 保存用户部门关联
     */
    private void saveUserDepts(Long userId, List<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds)) {
            return;
        }
        deptIds.stream()
                .map(deptId -> SysUserDept.create().setUserId(userId).setDeptId(deptId).setIsDefault(0))
                .forEach(sysUserDeptMapper::insert);
    }

    /**
     * 保存用户岗位关联
     */
    private void saveUserPosts(Long userId, List<Long> postIds) {
        if (CollectionUtils.isEmpty(postIds)) {
            return;
        }
        postIds.stream()
                .map(postId -> SysUserPost.create().setUserId(userId).setPostId(postId))
                .forEach(sysUserPostMapper::insert);
    }

    /**
     * 批量转换为VO（避免N+1查询）
     */
    private List<UserVO> convertToVOList(List<SysUser> users) {
        if (CollectionUtils.isEmpty(users)) {
            return new ArrayList<>();
        }

        List<Long> userIds = users.stream().map(SysUser::getId).collect(Collectors.toList());

        // 批量查询用户角色关联
        List<SysUserRole> allUserRoles = sysUserRoleMapper.selectListByQuery(
                QueryWrapper.create().in(SysUserRole::getUserId, userIds)
        );

        // 批量查询用户部门关联
        List<SysUserDept> allUserDepts = sysUserDeptMapper.selectListByQuery(
                QueryWrapper.create().in(SysUserDept::getUserId, userIds)
        );

        // 批量查询用户岗位关联
        List<SysUserPost> allUserPosts = sysUserPostMapper.selectListByQuery(
                QueryWrapper.create().in(SysUserPost::getUserId, userIds)
        );

        // 收集所有角色ID、部门ID、岗位ID
        Set<Long> roleIds = allUserRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toSet());
        Set<Long> deptIds = allUserDepts.stream().map(SysUserDept::getDeptId).collect(Collectors.toSet());
        Set<Long> postIds = allUserPosts.stream().map(SysUserPost::getPostId).collect(Collectors.toSet());

        // 批量查询角色、部门、岗位
        Map<Long, String> roleNameMap = new HashMap<>();
        Map<Long, String> deptNameMap = new HashMap<>();
        Map<Long, String> postNameMap = new HashMap<>();

        if (!roleIds.isEmpty()) {
            List<SysRole> roles = sysRoleMapper.selectListByIds(roleIds);
            roleNameMap = roles.stream().collect(Collectors.toMap(SysRole::getId, SysRole::getRoleName));
        }
        if (!deptIds.isEmpty()) {
            List<SysDept> depts = sysDeptMapper.selectListByIds(deptIds);
            deptNameMap = depts.stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
        }
        if (!postIds.isEmpty()) {
            List<SysPost> posts = sysPostMapper.selectListByIds(postIds);
            postNameMap = posts.stream().collect(Collectors.toMap(SysPost::getId, SysPost::getPostName));
        }

        // 按用户ID分组
        Map<Long, List<Long>> userRoleIdsMap = new HashMap<>();
        Map<Long, List<Long>> userDeptIdsMap = new HashMap<>();
        Map<Long, List<Long>> userPostIdsMap = new HashMap<>();

        for (SysUserRole ur : allUserRoles) {
            userRoleIdsMap.computeIfAbsent(ur.getUserId(), k -> new ArrayList<>()).add(ur.getRoleId());
        }
        for (SysUserDept ud : allUserDepts) {
            userDeptIdsMap.computeIfAbsent(ud.getUserId(), k -> new ArrayList<>()).add(ud.getDeptId());
        }
        for (SysUserPost up : allUserPosts) {
            userPostIdsMap.computeIfAbsent(up.getUserId(), k -> new ArrayList<>()).add(up.getPostId());
        }

        // 转换
        Map<Long, String> finalRoleNameMap = roleNameMap;
        Map<Long, String> finalDeptNameMap = deptNameMap;
        Map<Long, String> finalPostNameMap = postNameMap;

        return users.stream().map(user -> {
            UserVO vo = BeanExUtils.convert(user, UserVO.class);

            // 设置角色
            List<Long> roleIdsList = userRoleIdsMap.getOrDefault(user.getId(), new ArrayList<>());
            vo.setRoleIds(roleIdsList);
            vo.setRoleNames(roleIdsList.stream()
                    .map(finalRoleNameMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));

            // 设置部门
            List<Long> deptIdsList = userDeptIdsMap.getOrDefault(user.getId(), new ArrayList<>());
            vo.setDeptIds(deptIdsList);
            vo.setDeptNames(deptIdsList.stream()
                    .map(finalDeptNameMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));

            // 设置岗位
            List<Long> postIdsList = userPostIdsMap.getOrDefault(user.getId(), new ArrayList<>());
            vo.setPostIds(postIdsList);
            vo.setPostNames(postIdsList.stream()
                    .map(finalPostNameMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 单个转换为VO（用于详情查询）
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = BeanExUtils.convert(user, UserVO.class);
        
        // 查询用户角色
        List<SysUserRole> userRoles = sysUserRoleMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserRole::getUserId, user.getId())
        );
        
        if (!CollectionUtils.isEmpty(userRoles)) {
            List<Long> roleIds = userRoles.stream()
                    .map(SysUserRole::getRoleId)
                    .collect(Collectors.toList());
            vo.setRoleIds(roleIds);
            
            // 查询角色名称
            List<SysRole> roles = sysRoleMapper.selectListByIds(roleIds);
            if (!CollectionUtils.isEmpty(roles)) {
                List<String> roleNames = roles.stream()
                        .map(SysRole::getRoleName)
                        .collect(Collectors.toList());
                vo.setRoleNames(roleNames);
            }
        } else {
            vo.setRoleIds(new ArrayList<>());
            vo.setRoleNames(new ArrayList<>());
        }
        
        // 查询用户部门
        List<SysUserDept> userDepts = sysUserDeptMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserDept::getUserId, user.getId())
        );
        if (!CollectionUtils.isEmpty(userDepts)) {
            List<Long> deptIds = userDepts.stream()
                    .map(SysUserDept::getDeptId)
                    .collect(Collectors.toList());
            vo.setDeptIds(deptIds);
            
            List<SysDept> depts = sysDeptMapper.selectListByIds(deptIds);
            if (!CollectionUtils.isEmpty(depts)) {
                vo.setDeptNames(depts.stream().map(SysDept::getDeptName).collect(Collectors.toList()));
            }
        } else {
            vo.setDeptIds(new ArrayList<>());
            vo.setDeptNames(new ArrayList<>());
        }
        
        // 查询用户岗位
        List<SysUserPost> userPosts = sysUserPostMapper.selectListByQuery(
                QueryWrapper.create().eq(SysUserPost::getUserId, user.getId())
        );
        if (!CollectionUtils.isEmpty(userPosts)) {
            List<Long> postIds = userPosts.stream()
                    .map(SysUserPost::getPostId)
                    .collect(Collectors.toList());
            vo.setPostIds(postIds);
            
            List<SysPost> posts = sysPostMapper.selectListByIds(postIds);
            if (!CollectionUtils.isEmpty(posts)) {
                vo.setPostNames(posts.stream().map(SysPost::getPostName).collect(Collectors.toList()));
            }
        } else {
            vo.setPostIds(new ArrayList<>());
            vo.setPostNames(new ArrayList<>());
        }
        
        return vo;
    }
    
    /**
     * 校验当前操作者是否有权管理目标账号。
     */
    private void assertManageable(Long userId) {
        if (!userMembershipService.canManageUser(userId)) {
            throw new BusinessException("无权操作该用户");
        }
    }
    
    // 部门切换相关方法已迁移至 UserDeptSwitchServiceImpl
}
