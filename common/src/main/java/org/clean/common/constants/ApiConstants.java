package org.clean.common.constants;

/**
 * API路径常量
 */
public interface ApiConstants {

    /**
     * API版本
     */
    String API_VERSION = "v1";

    /**
     * 移动端API前缀
     */
    String MOBILE_API_PREFIX = "/mobile/api/" + API_VERSION;

    /**
     * 门户端API前缀
     */
    String PORTAL_API_PREFIX = "/portal/api/" + API_VERSION;

    /**
     * 管理端API前缀
     */
    String ADMIN_API_PREFIX = "/admin/api/" + API_VERSION;

    /**
     * 通用API模块
     */
    interface Common {
        String AUTH = "/auth";
        String USER = "/user";
        String DICT = "/dict";
        String FILE = "/file";
    }

    /**
     * 管理端API模块
     */
    interface Admin {
        String ROLE = "/role";
        String MENU = "/menu";
        String PERMISSION = "/permission";
        String LOG = "/log";
        String SYSTEM = "/system";
        String ARTICLE = "/article";
        String ARTICLE_CATEGORY = "/article-category";
        String ARTICLE_TAG = "/article-tag";
    }

    /**
     * 移动端API模块
     */
    interface Mobile {
        String PROFILE = "/profile";
        String NOTIFICATION = "/notification";
    }

    /**
     * 门户端API模块
     */
    interface Portal {
        String NEWS = "/news";
        String ARTICLE = "/article";
        String CATEGORY = "/category";
    }
}