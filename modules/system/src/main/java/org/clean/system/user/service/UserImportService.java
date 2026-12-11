package org.clean.system.user.service;

import com.alibaba.excel.EasyExcel;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.enums.DeptStatusEnum;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.user.dto.UserImportRow;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.enums.SysUserStateEnum;
import org.clean.system.user.enums.UserCategoryEnum;
import org.clean.system.user.entity.BUserMembership;
import org.clean.system.user.mapper.BUserMembershipMapper;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.userDept.entity.SysUserDept;
import org.clean.system.userDept.mapper.SysUserDeptMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户 Excel 导入（导入能力参考实现）。
 *
 * <p>流程：下载模板 → 填写 → 上传 → 逐行校验（必填/格式/唯一性/部门存在）→
 * 合法行入库（含部门关联），失败行收集错误明细一次性返回。
 * 其他业务模块需要导入能力时，参照本类 + SysUserController 的两个端点复制即可。
 *
 * <p>注意：本系统登录流程要求用户必须关联部门（见 AbstractLoginProvider#getDefaultDeptId），
 * 因此导入时"部门"列为必填并会建立 sys_user_dept 关联，否则导入出的账号无法登录。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserImportService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysUserDeptMapper sysUserDeptMapper;
    private final BUserMembershipMapper membershipMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /** 校验通过的行（携带解析出的部门ID） */
    private record ValidRow(UserImportRow row, Long deptId) {
    }

    /**
     * 逐行校验并导入，返回统计与错误明细
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importUsers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }
        List<UserImportRow> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(UserImportRow.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            log.error("解析导入文件失败", e);
            throw new BusinessException("文件解析失败，请使用系统提供的导入模板");
        }
        if (rows == null || rows.isEmpty()) {
            throw new BusinessException("导入文件中没有数据");
        }

        List<Map<String, Object>> errors = new ArrayList<>();
        List<ValidRow> validRows = new ArrayList<>();
        Set<String> seenUsernames = new HashSet<>();
        Set<String> seenPhones = new HashSet<>();

        for (int i = 0; i < rows.size(); i++) {
            UserImportRow row = rows.get(i);
            int excelRow = i + 2; // 模板第 1 行是表头
            String error = validateRow(row, excelRow, seenUsernames, seenPhones);
            Long deptId = null;
            if (error == null) {
                // 部门校验与解析：登录要求用户必须关联启用状态的部门
                String deptName = row.getDeptName().trim();
                SysDept dept = sysDeptMapper.selectOneByQuery(QueryWrapper.create()
                        .where(SysDept::getDeptName).eq(deptName));
                if (dept == null) {
                    error = "部门「" + deptName + "」不存在";
                } else if (dept.getStatus() != DeptStatusEnum.ENABLE) {
                    error = "部门「" + deptName + "」已被禁用";
                } else {
                    deptId = dept.getId();
                }
            }
            if (error != null) {
                Map<String, Object> err = new LinkedHashMap<>();
                err.put("row", excelRow);
                err.put("message", error);
                errors.add(err);
            } else {
                validRows.add(new ValidRow(row, deptId));
                if (StringUtils.hasText(row.getUsername())) {
                    seenUsernames.add(row.getUsername().trim());
                }
                if (StringUtils.hasText(row.getPhone())) {
                    seenPhones.add(row.getPhone().trim());
                }
            }
        }

        List<String> successUsernames = new ArrayList<>();
        for (ValidRow valid : validRows) {
            UserImportRow row = valid.row();
            SysUser user = new SysUser();
            user.setTenantId(TenantContextHolder.getTenantId());
            user.setUsername(row.getUsername().trim());
            user.setNickname(StringUtils.hasText(row.getNickname()) ? row.getNickname().trim() : row.getUsername().trim());
            user.setRealName(StringUtils.hasText(row.getRealName()) ? row.getRealName().trim() : row.getUsername().trim());
            user.setPhone(StringUtils.hasText(row.getPhone()) ? row.getPhone().trim() : null);
            user.setEmail(StringUtils.hasText(row.getEmail()) ? row.getEmail().trim() : null);
            user.setRemark(StringUtils.hasText(row.getRemark()) ? row.getRemark().trim() : null);
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setState(SysUserStateEnum.ENABLE);
            user.setUserCategory(UserCategoryEnum.B);
            sysUserMapper.insert(user);

            // 建立部门关联（标记为默认部门，登录时据此确定数据权限范围）
            SysUserDept userDept = SysUserDept.create()
                    .setUserId(user.getId())
                    .setDeptId(valid.deptId())
                    .setIsDefault(1);
            sysUserDeptMapper.insert(userDept);
            ensureMembership(user.getId(), valid.deptId());

            successUsernames.add(user.getUsername());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", rows.size());
        result.put("success", successUsernames.size());
        result.put("fail", errors.size());
        result.put("errors", errors);
        result.put("successUsernames", successUsernames);
        log.info("用户导入完成：总数={}, 成功={}, 失败={}", rows.size(), successUsernames.size(), errors.size());
        return result;
    }

    private String validateRow(UserImportRow row, int excelRow, Set<String> seenUsernames, Set<String> seenPhones) {
        String username = row.getUsername() == null ? null : row.getUsername().trim();
        if (!StringUtils.hasText(username)) {
            return "用户名不能为空";
        }
        if (seenUsernames.contains(username)) {
            return "用户名「" + username + "」在文件中重复";
        }
        if (!username.matches("^[a-zA-Z0-9_-]{3,30}$")) {
            return "用户名「" + username + "」不合法（3-30 位字母/数字/下划线/中划线）";
        }
        if (sysUserMapper.selectCountByQuery(
                QueryWrapper.create().where(SysUser::getUsername).eq(username)) > 0) {
            return "用户名「" + username + "」已存在";
        }
        if (!StringUtils.hasText(row.getNickname())) {
            return "昵称不能为空";
        }
        if (!StringUtils.hasText(row.getDeptName())) {
            return "部门不能为空（用户登录需关联部门）";
        }
        if (StringUtils.hasText(row.getPhone())) {
            String phone = row.getPhone().trim();
            if (!phone.matches("^1[3-9]\\d{9}$")) {
                return "手机号「" + phone + "」格式不正确";
            }
            if (seenPhones.contains(phone)) {
                return "手机号「" + phone + "」在文件中重复";
            }
            if (sysUserMapper.selectCountByQuery(
                    QueryWrapper.create().where(SysUser::getPhone).eq(phone)) > 0) {
                return "手机号「" + phone + "」已存在";
            }
        }
        if (StringUtils.hasText(row.getEmail())) {
            String email = row.getEmail().trim();
            if (!email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                return "邮箱「" + email + "」格式不正确";
            }
            if (sysUserMapper.selectCountByQuery(
                    QueryWrapper.create().where(SysUser::getEmail).eq(email)) > 0) {
                return "邮箱「" + email + "」已存在";
            }
        }
        return null;
    }

    /**
     * 导入用户属于某个部门时，同步商家成员关系。
     */
    private void ensureMembership(Long userId, Long deptId) {
        SysDept dept = sysDeptMapper.selectOneById(deptId);
        if (dept == null || dept.getTenantId() == null) {
            return;
        }
        long count = membershipMapper.selectCountByQuery(QueryWrapper.create()
                .eq(BUserMembership::getUserId, userId)
                .eq(BUserMembership::getTenantId, dept.getTenantId()));
        if (count > 0) {
            return;
        }
        BUserMembership membership = new BUserMembership();
        membership.setUserId(userId);
        membership.setTenantId(dept.getTenantId());
        membership.setStatus(1);
        membershipMapper.insert(membership);
    }
}
