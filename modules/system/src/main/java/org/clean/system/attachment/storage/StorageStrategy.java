package org.clean.system.attachment.storage;

import java.io.InputStream;

/**
 * 存储策略接口
 */
public interface StorageStrategy {

    /**
     * 获取存储类型标识
     */
    String getStorageType();

    /**
     * 上传文件
     *
     * @param inputStream 文件输入流
     * @param fileKey     文件Key（相对路径或OSS Key）
     * @param contentType 文件类型
     * @return 访问URL
     */
    String upload(InputStream inputStream, String fileKey, String contentType);

    /**
     * 删除文件
     *
     * @param fileKey 文件Key
     * @return 是否删除成功
     */
    boolean delete(String fileKey);

    /**
     * 获取文件访问URL
     *
     * @param fileKey 文件Key
     * @return 访问URL
     */
    String getUrl(String fileKey);

    /**
     * 下载文件
     *
     * @param fileKey 文件Key
     * @return 文件输入流
     */
    InputStream download(String fileKey);

    /**
     * 判断文件是否存在
     *
     * @param fileKey 文件Key
     * @return 是否存在
     */
    boolean exists(String fileKey);
}
