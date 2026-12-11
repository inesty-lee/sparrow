package org.clean.common.secure;

import lombok.Getter;
import lombok.ToString;

import java.util.List;

/**
 * 一次查询应生效的数据权限范围（请求级）。
 * <p>
 * 由「角色-菜单数据权限」等请求级配置在进入业务前解析好并放入上下文，
 * 其优先级高于登录会话中按角色计算出的范围。
 */
@Getter
@ToString
public class DataPermissionScope {

    /** 是否拥有全部数据权限 */
    private final boolean all;
    /** 是否仅本人数据（按 create_by 过滤） */
    private final boolean selfOnly;
    /** 可查看的部门ID列表 */
    private final List<Long> deptIds;

    private DataPermissionScope(boolean all, boolean selfOnly, List<Long> deptIds) {
        this.all = all;
        this.selfOnly = selfOnly;
        this.deptIds = deptIds;
    }

    public static DataPermissionScope all() {
        return new DataPermissionScope(true, false, null);
    }

    public static DataPermissionScope selfOnly() {
        return new DataPermissionScope(false, true, null);
    }

    public static DataPermissionScope ofDeptIds(List<Long> deptIds) {
        return new DataPermissionScope(false, false, deptIds);
    }
}
