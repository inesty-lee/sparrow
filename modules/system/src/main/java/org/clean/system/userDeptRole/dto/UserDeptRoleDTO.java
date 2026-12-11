package org.clean.system.userDeptRole.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserDeptRoleDTO {

    private Long userId;

    private Long deptId;

    private List<Long> roleIds;
}
