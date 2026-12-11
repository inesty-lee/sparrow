package org.clean.system.userDeptRole.entity;

import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 用户-部门-角色关联（部门级角色）
 * 一个用户在不同部门下可拥有不同角色，登录后按当前部门加载权限与菜单
 */
@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Accessors(chain = true)
@Table("sys_user_dept_role")
public class SysUserDeptRole extends Model<SysUserDeptRole> {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long deptId;

    private Long roleId;

    private LocalDateTime createTime;

    private Long createBy;
}
