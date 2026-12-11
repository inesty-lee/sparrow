package org.clean.system.attachment.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 附件VO
 */
@Data
public class AttachmentVO {

    private Long id;
    private String fileName;
    private String fileKey;
    private Long fileSize;
    private String fileType;
    private String fileExt;
    private String storageType;
    private String url;
    private String bizType;
    private Long bizId;
    private String uploaderName;
    private LocalDateTime createTime;

    /**
     * 文件大小格式化
     */
    private String fileSizeStr;
}
