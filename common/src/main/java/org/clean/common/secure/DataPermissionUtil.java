package org.clean.common.secure;

import java.util.function.Supplier;

/**
 * 数据权限工具类
 */
public class DataPermissionUtil {

    private DataPermissionUtil() {}

    /**
     * 跳过数据权限过滤（需要在 try-finally 中使用）
     */
    public static void skip() {
        DataPermissionContextHolder.setSkip(true);
    }

    /**
     * 恢复数据权限过滤
     */
    public static void restore() {
        DataPermissionContextHolder.clearSkip();
    }

    /**
     * 在跳过数据权限的情况下执行查询
     */
    public static <T> T withoutDataPermission(Supplier<T> query) {
        DataPermissionContextHolder.setSkip(true);
        try {
            return query.get();
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    /**
     * 在跳过数据权限的情况下执行操作（无返回值）
     */
    public static void withoutDataPermission(Runnable action) {
        DataPermissionContextHolder.setSkip(true);
        try {
            action.run();
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }
}
