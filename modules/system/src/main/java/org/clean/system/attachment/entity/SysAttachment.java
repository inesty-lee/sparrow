package org.clean.system.attachment.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import org.clean.common.core.BaseEntity;

/**
 * 附件实体
 */
@Data
@Table("sys_attachment")
public class SysAttachment extends BaseEntity<SysAttachment> {

    @Id
    private Long id;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 存储Key（路径或OSS Key）
     */
    private String fileKey;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件MIME类型
     */
    private String fileType;

    /**
     * 文件扩展名
     */
    private String fileExt;

    /**
     * 存储类型：local, aliyun_oss, minio
     */
    private String storageType;

    /**
     * OSS Bucket名称
     */
    private String bucket;

    /**
     * 访问URL
     */
    private String url;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 关联业务ID
     */
    private Long bizId;

}
