package org.clean.system.attachment.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;

/**
 * 阿里云OSS存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "aliyun_oss")
public class AliyunOssStorageStrategy implements StorageStrategy {

    private final StorageProperties properties;
    private OSS ossClient;

    @PostConstruct
    public void init() {
        StorageProperties.AliyunOss config = properties.getAliyunOss();
        if (StringUtils.hasText(config.getEndpoint()) && 
            StringUtils.hasText(config.getAccessKeyId()) && 
            StringUtils.hasText(config.getAccessKeySecret())) {
            this.ossClient = new OSSClientBuilder().build(
                    config.getEndpoint(),
                    config.getAccessKeyId(),
                    config.getAccessKeySecret()
            );
            log.info("阿里云OSS客户端初始化成功");
        }
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }

    @Override
    public String getStorageType() {
        return "aliyun_oss";
    }

    @Override
    public String upload(InputStream inputStream, String fileKey, String contentType) {
        StorageProperties.AliyunOss config = properties.getAliyunOss();
        
        ObjectMetadata metadata = new ObjectMetadata();
        if (StringUtils.hasText(contentType)) {
            metadata.setContentType(contentType);
        }
        
        ossClient.putObject(config.getBucketName(), fileKey, inputStream, metadata);
        log.info("阿里云OSS上传成功: {}", fileKey);
        
        return getUrl(fileKey);
    }

    @Override
    public boolean delete(String fileKey) {
        try {
            StorageProperties.AliyunOss config = properties.getAliyunOss();
            ossClient.deleteObject(config.getBucketName(), fileKey);
            log.info("阿里云OSS删除成功: {}", fileKey);
            return true;
        } catch (Exception e) {
            log.error("阿里云OSS删除失败: {}", fileKey, e);
            return false;
        }
    }

    @Override
    public String getUrl(String fileKey) {
        StorageProperties.AliyunOss config = properties.getAliyunOss();
        if (StringUtils.hasText(config.getDomain())) {
            return config.getDomain() + "/" + fileKey;
        }
        return "https://" + config.getBucketName() + "." + config.getEndpoint() + "/" + fileKey;
    }

    @Override
    public InputStream download(String fileKey) {
        try {
            StorageProperties.AliyunOss config = properties.getAliyunOss();
            return ossClient.getObject(config.getBucketName(), fileKey).getObjectContent();
        } catch (Exception e) {
            log.error("阿里云OSS下载失败: {}", fileKey, e);
            return null;
        }
    }

    @Override
    public boolean exists(String fileKey) {
        StorageProperties.AliyunOss config = properties.getAliyunOss();
        return ossClient.doesObjectExist(config.getBucketName(), fileKey);
    }
}
