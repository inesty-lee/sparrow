package org.clean.system.attachment.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 存储配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    /**
     * 存储类型：local, aliyun_oss, minio, tencent_cos
     */
    private String type = "local";

    /**
     * 本地存储配置
     */
    private Local local = new Local();

    /**
     * 阿里云OSS配置
     */
    private AliyunOss aliyunOss = new AliyunOss();

    /**
     * MinIO配置
     */
    private Minio minio = new Minio();

    /**
     * 腾讯云COS配置
     */
    private TencentCos tencentCos = new TencentCos();

    @Data
    public static class Local {
        /**
         * 本地存储路径
         */
        private String basePath = "./upload";
        
        /**
         * 访问域名（不配置则使用相对路径）
         */
        private String domain = "";
    }

    @Data
    public static class AliyunOss {
        private String endpoint;
        private String accessKeyId;
        private String accessKeySecret;
        private String bucketName;
        private String domain;
    }

    @Data
    public static class Minio {
        private String endpoint;
        private String accessKey;
        private String secretKey;
        private String bucketName;
    }

    @Data
    public static class TencentCos {
        private String region;
        private String secretId;
        private String secretKey;
        private String bucketName;
        private String domain;
    }
}
