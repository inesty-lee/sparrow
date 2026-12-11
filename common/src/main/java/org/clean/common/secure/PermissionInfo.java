package org.clean.common.secure;

import lombok.Data;

import java.util.List;

@Data
public class PermissionInfo {

    private List<Long> tenantList;
    private List<String> permList;
    private List<Long> roleIdList;
    private List<String> postList;

}
