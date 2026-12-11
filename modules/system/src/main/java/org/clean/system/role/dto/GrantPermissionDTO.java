package org.clean.system.role.dto;

import lombok.Data;

import java.util.ArrayList;

@Data
public class GrantPermissionDTO {
    private Long roleId;
    private ArrayList<Long> permList;
}
