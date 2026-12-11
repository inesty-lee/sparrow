package org.clean.system.dict.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.SpringContextHolder;
import org.clean.system.dict.entity.SysDict;
import org.clean.system.dict.mapper.SysDictMapper;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 字典缓存工具类（基于 Redis，参考 doer-hro 演进版适配 sparrow 树形模型）。
 *
 * <p>缓存策略：
 * 1. 首次按分类编码取字典时，从数据库查询并写入 Redis 缓存
 * 2. 字典数据变更（增删改）时由 SysDictServiceImpl 调用 {@link #evictAllDictCache} 清缓存
 * 3. 统一使用 StringRedisTemplate（纯字符串 key），保证 keys 通配匹配可靠
 *
 * <p>缓存 key 格式：dict:cache:v1:{tenantId}:{categoryCode}
 * 缓存值：该分类下字典记录的 JSON（含分类行与字典项行，按 sort 排序；带 24 小时 TTL 兜底）
 *
 * <p>与 doer-hro 的差异：本系统字典为纯租户隔离（无"租户覆盖全局字典"语义），
 * 查询直接走 MyBatis-Flex 租户插件，无需忽略租户过滤。
 */
@Slf4j
public class DictCacheHelper {

    private static final String CACHE_KEY_PREFIX = "dict:cache:v1:";
    private static final Duration CACHE_TTL = Duration.ofHours(24);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private DictCacheHelper() {
    }

    /**
     * 构建缓存 key（区分租户；未登录上下文回退默认租户）
     */
    private static String buildCacheKey(String categoryCode) {
        Long tenantId = TenantContextHolder.getTenantIdOrDefault();
        return CACHE_KEY_PREFIX + tenantId + ":" + categoryCode;
    }

    private static StringRedisTemplate getStringRedisTemplate() {
        return SpringContextHolder.getBean(StringRedisTemplate.class);
    }

    private static SysDictMapper getSysDictMapper() {
        return SpringContextHolder.getBean(SysDictMapper.class);
    }

    /**
     * 获取缓存的字典列表（含分类行与字典项行，按 sort 排序）。
     * 缓存未命中时从数据库查询并写入缓存；Redis 异常时降级直查数据库。
     *
     * @param categoryCode 分类编码（精确匹配）
     * @return 字典列表（按 sort 排序）
     */
    public static List<SysDict> getCachedDictList(String categoryCode) {
        if (categoryCode == null || categoryCode.isEmpty()) {
            return Collections.emptyList();
        }

        String cacheKey = buildCacheKey(categoryCode);
        try {
            StringRedisTemplate redis = getStringRedisTemplate();
            String cached = redis.opsForValue().get(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return OBJECT_MAPPER.readValue(cached, new TypeReference<List<SysDict>>() {});
            }
            List<SysDict> list = queryDictFromDb(categoryCode);
            redis.opsForValue().set(cacheKey, OBJECT_MAPPER.writeValueAsString(list), CACHE_TTL);
            return list;
        } catch (Exception e) {
            log.error("字典缓存操作失败，降级直查数据库: categoryCode={}", categoryCode, e);
            return queryDictFromDb(categoryCode);
        }
    }

    /**
     * 查询某分类下的字典记录（本租户，按 sort 排序）
     */
    private static List<SysDict> queryDictFromDb(String categoryCode) {
        return getSysDictMapper().selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .where(SysDict::getCategoryCode).eq(categoryCode)
                        .orderBy(SysDict::getSort, true));
    }

    /**
     * 清除指定分类的字典缓存（当前租户）
     */
    public static void evictDictCache(String categoryCode) {
        if (categoryCode == null || categoryCode.isEmpty()) {
            return;
        }
        try {
            getStringRedisTemplate().delete(buildCacheKey(categoryCode));
            log.debug("清除字典缓存: categoryCode={}", categoryCode);
        } catch (Exception e) {
            log.error("清除字典缓存失败: categoryCode={}", categoryCode, e);
        }
    }

    /**
     * 清空当前租户的全部字典缓存。
     * 用于字典数据变更后的一次性缓存刷新（Redis 不可用时静默忽略，
     * 由 24 小时 TTL 兜底过期）。
     */
    public static void evictAllDictCache() {
        try {
            StringRedisTemplate redis = getStringRedisTemplate();
            String pattern = CACHE_KEY_PREFIX + TenantContextHolder.getTenantIdOrDefault() + ":*";
            Set<String> keys = redis.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redis.delete(keys);
                log.info("清空字典缓存，共清除 {} 个 key", keys.size());
            }
        } catch (Exception e) {
            log.error("清空字典缓存失败", e);
        }
    }
}
