package org.clean.common.constants;

/**
 * 系统常量
 */
public interface SystemConstants {

    /**
     * 系统默认字符集
     */
    String DEFAULT_CHARSET = "UTF-8";

    /**
     * 默认分页大小
     */
    Integer DEFAULT_PAGE_SIZE = 20;

    /**
     * 最大分页大小
     */
    Integer MAX_PAGE_SIZE = 1000;

    /**
     * 用户状态
     */
    interface UserStatus {
        /** 正常 */
        Integer NORMAL = 1;
        /** 禁用 */
        Integer DISABLED = 0;
    }

    /**
     * 删除标记
     */
    interface DelFlag {
        /** 未删除 */
        Integer NOT_DELETED = 0;
        /** 已删除 */
        Integer DELETED = 1;
    }

    /**
     * 菜单类型
     */
    interface MenuType {
        /** 目录 */
        String DIRECTORY = "M";
        /** 菜单 */
        String MENU = "C";
        /** 按钮 */
        String BUTTON = "F";
    }

    /**
     * 数据权限
     */
    interface DataScope {
        /** 全部数据权限 */
        String ALL = "1";
        /** 部门数据权限 */
        String DEPT = "2";
        /** 部门及以下数据权限 */
        String DEPT_AND_CHILD = "3";
        /** 仅本人数据权限 */
        String SELF = "4";
    }
}