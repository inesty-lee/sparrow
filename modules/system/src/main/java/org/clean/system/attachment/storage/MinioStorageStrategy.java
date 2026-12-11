package org.clean.system.attachment.storage;

import io.minio.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;

/**
 * MinIO存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "minio")
public class MinioStorageStrategy implements StorageStrategy {

    private final StorageProperties properties;
    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        StorageProperties.Minio config = properties.getMinio();
        if (StringUtils.hasText(config.getEndpoint()) &&
            StringUtils.hasText(config.getAccessKey()) &&
            StringUtils.hasText(config.getSecretKey())) {
            this.minioClient = MinioClient.builder()
                    .endpoint(config.getEndpoint())
                    .credentials(config.getAccessKey(), config.getSecretKey())
                    .build();
            log.info("MinIO客户端初始化成功");
            
            // 确保bucket存在
            ensureBucketExists(config.getBucketName());
        }
    }

    private void ensureBucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("MinIO Bucket创建成功: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("MinIO Bucket检查/创建失败", e);
        }
    }

    @Override
    public String getStorageType() {
        return "minio";
    }

    @Override
    public String upload(InputStream inputStream, String fileKey, String contentType) {
        try {
            StorageProperties.Minio config = properties.getMinio();
            
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(config.getBucketName())
                    .object(fileKey)
                    .stream(inputStream, -1, 10485760); // 10MB分片
            
            if (StringUtils.hasText(contentType)) {
                builder.contentType(contentType);
            }
            
            minioClient.putObject(builder.build());
            log.info("MinIO上传成功: {}", fileKey);
            
            return getUrl(fileKey);
        } catch (Exception e) {
            log.error("MinIO上传失败: {}", fileKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public boolean delete(String fileKey) {
        try {
            StorageProperties.Minio config = properties.getMinio();
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(config.getBucketName())
                    .object(fileKey)
                    .build());
            log.info("MinIO删除成功: {}", fileKey);
            return true;
        } catch (Exception e) {
            log.error("MinIO删除失败: {}", fileKey, e);
            return false;
        }
    }

    @Override
    public String getUrl(String fileKey) {
        StorageProperties.Minio config = properties.getMinio();
        return config.getEndpoint() + "/" + config.getBucketName() + "/" + fileKey;
    }

    @Override
    public InputStream download(String fileKey) {
        try {
            StorageProperties.Minio config = properties.getMinio();
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(config.getBucketName())
                    .object(fileKey)
                    .build());
        } catch (Exception e) {
            log.error("MinIO下载失败: {}", fileKey, e);
            return null;
        }
    }

    @Override
    public boolean exists(String fileKey) {
        try {
            StorageProperties.Minio config = properties.getMinio();
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket(config.getBucketName())
                    .object(fileKey)
                    .build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
