package org.clean.system.attachment.service;

import org.clean.system.attachment.dto.StorageConfigDTO;
import org.clean.system.attachment.entity.SysStorageConfig;
import org.clean.system.attachment.vo.StorageConfigVO;

import java.util.List;

/**
 * 存储配置服务接口
 */
public interface SysStorageConfigService {

    /**
     * 获取所有存储配置
     */
    List<StorageConfigVO> list();

    /**
     * 获取配置详情
     */
    StorageConfigVO getById(Long id);

    /**
     * 获取默认存储配置
     */
    SysStorageConfig getDefault();

    /**
     * 新增配置
     */
    void save(StorageConfigDTO dto);

    /**
     * 修改配置
     */
    void update(StorageConfigDTO dto);

    /**
     * 删除配置
     */
    void delete(Long id);

    /**
     * 设为默认
     */
    void setDefault(Long id);

    /**
     * 启用/禁用
     */
    void updateState(Long id, Integer state);

    /**
     * 测试连接
     */
    boolean testConnection(Long id);
}
