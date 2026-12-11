package org.clean.system.attachment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 存储配置DTO
 */
@Data
public class StorageConfigDTO {

    private Long id;

    @NotBlank(message = "配置Key不能为空")
    private String configKey;

    @NotBlank(message = "配置名称不能为空")
    private String configName;

    @NotBlank(message = "存储类型不能为空")
    private String storageType;

    /**
     * OSS Endpoint（阿里云OSS、MinIO必填）
     */
    private String endpoint;

    /**
     * 地域（腾讯云COS必填）
     */
    private String region;

    /**
     * Access Key / SecretId
     */
    private String accessKey;

    /**
     * Secret Key（新增或修改时传入）
     */
    private String secretKey;

    /**
     * Bucket名称
     */
    private String bucket;

    /**
     * 基础路径（本地存储必填）
     */
    private String basePath;

    /**
     * 访问域名
     */
    private String domain;

    /**
     * 备注
     */
    private String remark;
}
