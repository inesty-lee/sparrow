package org.clean.system.attachment.storage;

import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.attachment.entity.SysStorageConfig;
import org.clean.system.attachment.mapper.SysStorageConfigMapper;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.clean.system.attachment.entity.table.SysStorageConfigTableDef.SYS_STORAGE_CONFIG;

/**
 * 存储策略工厂
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StorageFactory {

    private final StorageProperties properties;
    private final List<StorageStrategy> strategies;
    private final SysStorageConfigMapper storageConfigMapper;
    private final Map<String, StorageStrategy> strategyMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (StorageStrategy strategy : strategies) {
            strategyMap.put(strategy.getStorageType(), strategy);
            log.info("注册存储策略: {}", strategy.getStorageType());
        }
    }

    /**
     * 获取当前配置的存储策略（优先从数据库读取默认配置）
     */
    public StorageStrategy getStrategy() {
        // 优先从数据库获取默认存储配置
        SysStorageConfig defaultConfig = getDefaultConfig();
        if (defaultConfig != null) {
            StorageStrategy strategy = strategyMap.get(defaultConfig.getStorageType());
            if (strategy != null) {
                log.debug("使用数据库配置的存储策略: {}", defaultConfig.getStorageType());
                return strategy;
            }
        }
        
        // 回退到配置文件
        String type = properties.getType();
        StorageStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            // 默认使用本地存储
            strategy = strategyMap.get("local");
        }
        log.debug("使用配置文件的存储策略: {}", strategy != null ? strategy.getStorageType() : "local");
        return strategy;
    }

    /**
     * 根据类型获取存储策略
     */
    public StorageStrategy getStrategy(String type) {
        return strategyMap.getOrDefault(type, strategyMap.get("local"));
    }

    /**
     * 获取数据库中的默认存储配置
     */
    public SysStorageConfig getDefaultConfig() {
        try {
            return storageConfigMapper.selectOneByQuery(
                QueryWrapper.create()
                    .where(SYS_STORAGE_CONFIG.IS_DEFAULT.eq(1))
                    .and(SYS_STORAGE_CONFIG.STATE.eq(1))
            );
        } catch (Exception e) {
            log.warn("获取默认存储配置失败: {}", e.getMessage());
            return null;
        }
    }
}
