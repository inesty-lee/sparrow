package org.clean.system.attachment.storage;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;

/**
 * 腾讯云COS存储策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "tencent_cos")
public class TencentCosStorageStrategy implements StorageStrategy {

    private final StorageProperties properties;
    private COSClient cosClient;

    @PostConstruct
    public void init() {
        StorageProperties.TencentCos config = properties.getTencentCos();
        COSCredentials cred = new BasicCOSCredentials(config.getSecretId(), config.getSecretKey());
        Region region = new Region(config.getRegion());
        ClientConfig clientConfig = new ClientConfig(region);
        this.cosClient = new COSClient(cred, clientConfig);
        log.info("腾讯云COS客户端初始化成功");
    }

    @PreDestroy
    public void destroy() {
        if (cosClient != null) {
            cosClient.shutdown();
        }
    }

    @Override
    public String getStorageType() {
        return "tencent_cos";
    }

    @Override
    public String upload(InputStream inputStream, String fileKey, String contentType) {
        try {
            StorageProperties.TencentCos config = properties.getTencentCos();
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                config.getBucketName(), fileKey, inputStream, metadata);
            cosClient.putObject(putObjectRequest);
            
            return getUrl(fileKey);
        } catch (Exception e) {
            log.error("腾讯云COS上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public boolean delete(String fileKey) {
        try {
            StorageProperties.TencentCos config = properties.getTencentCos();
            cosClient.deleteObject(config.getBucketName(), fileKey);
            return true;
        } catch (Exception e) {
            log.error("腾讯云COS删除失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String getUrl(String fileKey) {
        StorageProperties.TencentCos config = properties.getTencentCos();
        if (StringUtils.hasText(config.getDomain())) {
            return config.getDomain() + "/" + fileKey;
        }
        // 默认COS访问地址
        return String.format("https://%s.cos.%s.myqcloud.com/%s",
            config.getBucketName(), config.getRegion(), fileKey);
    }

    @Override
    public InputStream download(String fileKey) {
        try {
            StorageProperties.TencentCos config = properties.getTencentCos();
            COSObject cosObject = cosClient.getObject(config.getBucketName(), fileKey);
            return cosObject.getObjectContent();
        } catch (Exception e) {
            log.error("腾讯云COS下载失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public boolean exists(String fileKey) {
        try {
            StorageProperties.TencentCos config = properties.getTencentCos();
            return cosClient.doesObjectExist(config.getBucketName(), fileKey);
        } catch (Exception e) {
            log.error("腾讯云COS检查文件失败: {}", e.getMessage(), e);
            return false;
        }
    }
}
