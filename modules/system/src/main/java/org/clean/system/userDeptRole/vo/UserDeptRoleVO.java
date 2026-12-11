package org.clean.system.userDeptRole.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserDeptRoleVO {

    private Long userId;

    private String username;

    private String nickname;

    private Long deptId;

    private String deptName;

    private List<Long> roleIds;

    private List<String> roleNames;
}
