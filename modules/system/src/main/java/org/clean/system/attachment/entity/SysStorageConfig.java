package org.clean.system.attachment.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntityWithoutTenant;

/**
 * 存储配置实体
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Table("sys_storage_config")
public class SysStorageConfig extends BaseEntityWithoutTenant<SysStorageConfig> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /**
     * 配置Key（唯一标识）
     */
    private String configKey;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 存储类型：local, aliyun_oss, minio, tencent_cos
     */
    private String storageType;

    /**
     * OSS Endpoint
     */
    private String endpoint;

    /**
     * 地域（腾讯云COS使用）
     */
    private String region;

    /**
     * Access Key / SecretId
     */
    private String accessKey;

    /**
     * Secret Key（应加密存储）
     */
    private String secretKey;

    /**
     * Bucket名称
     */
    private String bucket;

    /**
     * 基础路径
     */
    private String basePath;

    /**
     * 访问域名
     */
    private String domain;

    /**
     * 是否默认：0-否，1-是
     */
    private Integer isDefault;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer state;

}
