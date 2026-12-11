package org.clean.cms.api.service;

import java.util.Map;

/**
 * CMS 门户聚合服务（公开接口用）
 */
public interface CmsPortalService {

    /**
     * 首页聚合数据：轮播图、置顶、推荐、最新文章
     */
    Map<String, Object> home(int topLimit, int recommendLimit, int latestLimit);
}
