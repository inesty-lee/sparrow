package org.clean.common.secure;

import cn.dev33.satoken.stp.StpUtil;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * 数据权限上下文
 * 存储当前用户的数据权限部门ID列表
 */
@UtilityClass
@Slf4j
public class DataPermissionContextHolder {

    private static final String DATA_PERMISSION_DEPT_KEY = "data_permission_dept_ids";
    private static final String DATA_PERMISSION_AREA_KEY = "data_permission_area_ids";
    private static final String DATA_PERMISSION_ALL = "data_permission_all";
    private static final String DATA_PERMISSION_SELF_ONLY = "data_permission_self_only";
    private static final String DATA_PERMISSION_USER_ID = "data_permission_user_id";
    private static final String DATA_PERMISSION_USER_DEPT_ID = "data_permission_user_dept_id";

    // ThreadLocal 用于标记跳过数据权限
    private static final ThreadLocal<Boolean> SKIP_FLAG = new ThreadLocal<>();

    // ThreadLocal 用于保存请求级数据权限范围（菜单级配置），优先级高于会话级角色范围
    private static final ThreadLocal<DataPermissionScope> MENU_SCOPE = new ThreadLocal<>();

    /**
     * 设置请求级数据权限范围（如命中菜单的 data_scope 配置）
     */
    public void setMenuScope(DataPermissionScope scope) {
        if (scope != null) {
            MENU_SCOPE.set(scope);
        }
    }

    /**
     * 获取请求级数据权限范围，无则返回 null（沿用会话级角色范围）
     */
    public DataPermissionScope getMenuScope() {
        return MENU_SCOPE.get();
    }

    /**
     * 清除请求级数据权限范围（请求结束后调用）
     */
    public void clearMenuScope() {
        MENU_SCOPE.remove();
    }

    /**
     * 设置跳过数据权限标记
     */
    public void setSkip(boolean skip) {
        SKIP_FLAG.set(skip);
    }

    /**
     * 是否跳过数据权限
     */
    public boolean isSkip() {
        Boolean skip = SKIP_FLAG.get();
        return Boolean.TRUE.equals(skip);
    }

    /**
     * 清除跳过标记
     */
    public void clearSkip() {
        SKIP_FLAG.remove();
    }

    /**
     * 设置当前用户的数据权限部门ID列表
     */
    public void setDeptIds(List<Long> deptIds) {
        if (deptIds != null) {
            StpUtil.getSession().set(DATA_PERMISSION_DEPT_KEY, deptIds);
        }
    }

    /**
     * 获取当前用户的数据权限部门ID列表
     */
    @SuppressWarnings("unchecked")
    public List<Long> getDeptIds() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_DEPT_KEY);
            if (o instanceof List) {
                return (List<Long>) o;
            }
        } catch (Exception e) {
            log.debug("获取数据权限部门列表失败: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * 设置当前用户的数据权限区域ID列表
     */
    public void setAreaIds(List<Long> areaIds) {
        if (areaIds != null) {
            StpUtil.getSession().set(DATA_PERMISSION_AREA_KEY, areaIds);
        }
    }

    /**
     * 获取当前用户的数据权限区域ID列表
     */
    @SuppressWarnings("unchecked")
    public List<Long> getAreaIds() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_AREA_KEY);
            if (o instanceof List) {
                return (List<Long>) o;
            }
        } catch (Exception e) {
            log.debug("获取数据权限区域列表失败: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * 设置是否拥有全部数据权限
     */
    public void setAllPermission(boolean all) {
        StpUtil.getSession().set(DATA_PERMISSION_ALL, all);
    }

    /**
     * 是否拥有全部数据权限
     */
    public boolean hasAllPermission() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_ALL);
            return Boolean.TRUE.equals(o);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置是否仅本人数据权限
     */
    public void setSelfOnly(boolean selfOnly) {
        StpUtil.getSession().set(DATA_PERMISSION_SELF_ONLY, selfOnly);
    }

    /**
     * 是否仅本人数据权限
     */
    public boolean isSelfOnly() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_SELF_ONLY);
            return Boolean.TRUE.equals(o);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置当前用户ID（用于仅本人数据过滤）
     */
    public void setCurrentUserId(Long userId) {
        if (userId != null) {
            StpUtil.getSession().set(DATA_PERMISSION_USER_ID, userId);
        }
    }

    /**
     * 获取当前用户ID
     */
    public Long getCurrentUserId() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_USER_ID);
            if (o instanceof Long) {
                return (Long) o;
            }
            if (o instanceof Number) {
                return ((Number) o).longValue();
            }
        } catch (Exception e) {
            log.debug("获取当前用户ID失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 设置当前用户部门ID（用于本部门数据过滤）
     */
    public void setCurrentUserDeptId(Long deptId) {
        if (deptId != null) {
            StpUtil.getSession().set(DATA_PERMISSION_USER_DEPT_ID, deptId);
        }
    }

    /**
     * 获取当前用户部门ID
     */
    public Long getCurrentUserDeptId() {
        try {
            Object o = StpUtil.getSession().get(DATA_PERMISSION_USER_DEPT_ID);
            if (o instanceof Long) {
                return (Long) o;
            }
            if (o instanceof Number) {
                return ((Number) o).longValue();
            }
        } catch (Exception e) {
            log.debug("获取当前用户部门ID失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 清除数据权限上下文
     */
    public void clear() {
        try {
            StpUtil.getSession().delete(DATA_PERMISSION_DEPT_KEY);
            StpUtil.getSession().delete(DATA_PERMISSION_AREA_KEY);
            StpUtil.getSession().delete(DATA_PERMISSION_ALL);
            StpUtil.getSession().delete(DATA_PERMISSION_SELF_ONLY);
            StpUtil.getSession().delete(DATA_PERMISSION_USER_ID);
            StpUtil.getSession().delete(DATA_PERMISSION_USER_DEPT_ID);
        } catch (Exception e) {
            log.debug("清除数据权限上下文失败: {}", e.getMessage());
        }
    }
}
