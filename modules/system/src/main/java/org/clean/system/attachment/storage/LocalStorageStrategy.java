package org.clean.system.attachment.storage;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.attachment.entity.SysStorageConfig;
import org.clean.system.attachment.mapper.SysStorageConfigMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.clean.system.attachment.entity.table.SysStorageConfigTableDef.SYS_STORAGE_CONFIG;

/**
 * 本地存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LocalStorageStrategy implements StorageStrategy {

    private final StorageProperties properties;
    private final SysStorageConfigMapper storageConfigMapper;

    @Override
    public String getStorageType() {
        return "local";
    }

    @Override
    public String upload(InputStream inputStream, String fileKey, String contentType) {
        try {
            Path filePath = getFilePath(fileKey);
            
            // 确保目录存在
            Files.createDirectories(filePath.getParent());
            
            // 写入文件
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("本地上传成功: {}", filePath);
            return getUrl(fileKey);
        } catch (IOException e) {
            log.error("本地上传失败: {}", fileKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public boolean delete(String fileKey) {
        try {
            Path filePath = getFilePath(fileKey);
            boolean deleted = Files.deleteIfExists(filePath);
            log.info("本地删除文件: {}, 结果: {}", filePath, deleted);
            return deleted;
        } catch (IOException e) {
            log.error("本地删除失败: {}", fileKey, e);
            return false;
        }
    }

    @Override
    public String getUrl(String fileKey) {
        // 优先从数据库获取域名配置
        SysStorageConfig config = getLocalConfig();
        String domain = config != null ? config.getDomain() : properties.getLocal().getDomain();
        
        if (StringUtils.hasText(domain)) {
            return domain + "/upload/" + fileKey;
        }
        return "/upload/" + fileKey;
    }

    @Override
    public InputStream download(String fileKey) {
        try {
            Path filePath = getFilePath(fileKey);
            if (Files.exists(filePath)) {
                return Files.newInputStream(filePath);
            }
            return null;
        } catch (IOException e) {
            log.error("本地下载失败: {}", fileKey, e);
            return null;
        }
    }

    @Override
    public boolean exists(String fileKey) {
        return Files.exists(getFilePath(fileKey));
    }

    private Path getFilePath(String fileKey) {
        String basePath = getBasePath();
        return Paths.get(basePath, fileKey);
    }

    /**
     * 获取存储基础路径（优先从数据库读取）
     */
    private String getBasePath() {
        SysStorageConfig config = getLocalConfig();
        if (config != null && StringUtils.hasText(config.getBasePath())) {
            log.debug("使用数据库配置的存储路径: {}", config.getBasePath());
            return config.getBasePath();
        }
        
        // 回退到配置文件
        String basePath = properties.getLocal().getBasePath();
        if (!StringUtils.hasText(basePath)) {
            basePath = "./upload";
        }
        log.debug("使用配置文件的存储路径: {}", basePath);
        return basePath;
    }

    /**
     * 获取本地存储的默认配置
     */
    private SysStorageConfig getLocalConfig() {
        try {
            return storageConfigMapper.selectOneByQuery(
                QueryWrapper.create()
                    .where(SYS_STORAGE_CONFIG.STORAGE_TYPE.eq("local"))
                    .and(SYS_STORAGE_CONFIG.IS_DEFAULT.eq(1))
                    .and(SYS_STORAGE_CONFIG.STATE.eq(1))
            );
        } catch (Exception e) {
            log.warn("获取本地存储配置失败: {}", e.getMessage());
            return null;
        }
    }
}
