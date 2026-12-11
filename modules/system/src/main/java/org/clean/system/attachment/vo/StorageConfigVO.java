package org.clean.system.attachment.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 存储配置VO（脱敏输出）
 */
@Data
public class StorageConfigVO {

    private Long id;

    private String configKey;

    private String configName;

    private String storageType;

    private String endpoint;

    private String region;

    /**
     * AccessKey（脱敏显示）
     */
    private String accessKey;

    private String bucket;

    private String basePath;

    private String domain;

    private Integer isDefault;

    private Integer state;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /**
     * 存储类型名称（用于展示）
     */
    private String storageTypeName;
}
