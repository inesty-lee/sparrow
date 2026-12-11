package org.clean.system.attachment.service;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.attachment.dto.StorageConfigDTO;
import org.clean.system.attachment.entity.SysStorageConfig;
import org.clean.system.attachment.mapper.SysStorageConfigMapper;
import org.clean.system.attachment.vo.StorageConfigVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.clean.system.attachment.entity.table.SysStorageConfigTableDef.SYS_STORAGE_CONFIG;

/**
 * 存储配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysStorageConfigServiceImpl implements SysStorageConfigService {

    private final SysStorageConfigMapper storageConfigMapper;

    private static final Map<String, String> STORAGE_TYPE_NAMES = new HashMap<>();
    
    static {
        STORAGE_TYPE_NAMES.put("local", "本地存储");
        STORAGE_TYPE_NAMES.put("aliyun_oss", "阿里云OSS");
        STORAGE_TYPE_NAMES.put("minio", "MinIO");
        STORAGE_TYPE_NAMES.put("tencent_cos", "腾讯云COS");
    }

    @Override
    public List<StorageConfigVO> list() {
        List<SysStorageConfig> list = storageConfigMapper.selectAll();
        return list.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public StorageConfigVO getById(Long id) {
        SysStorageConfig config = storageConfigMapper.selectOneById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        return toVO(config);
    }

    @Override
    public SysStorageConfig getDefault() {
        return storageConfigMapper.selectOneByQuery(
            QueryWrapper.create()
                .where(SYS_STORAGE_CONFIG.IS_DEFAULT.eq(1))
                .and(SYS_STORAGE_CONFIG.STATE.eq(1))
        );
    }

    @Override
    @Transactional
    public void save(StorageConfigDTO dto) {
        // 检查configKey是否重复
        SysStorageConfig existing = storageConfigMapper.selectOneByQuery(
            QueryWrapper.create().where(SYS_STORAGE_CONFIG.CONFIG_KEY.eq(dto.getConfigKey()))
        );
        if (existing != null) {
            throw new BusinessException("配置Key已存在");
        }

        SysStorageConfig config = BeanExUtils.convert(dto, SysStorageConfig.class);
        config.setState(1);
        config.setIsDefault(0);
        storageConfigMapper.insert(config);
        log.info("新增存储配置: {}", dto.getConfigKey());
    }

    @Override
    @Transactional
    public void update(StorageConfigDTO dto) {
        SysStorageConfig config = storageConfigMapper.selectOneById(dto.getId());
        if (config == null) {
            throw new BusinessException("配置不存在");
        }

        // 检查configKey是否重复（排除自己）
        SysStorageConfig existing = storageConfigMapper.selectOneByQuery(
            QueryWrapper.create()
                .where(SYS_STORAGE_CONFIG.CONFIG_KEY.eq(dto.getConfigKey()))
                .and(SYS_STORAGE_CONFIG.ID.ne(dto.getId()))
        );
        if (existing != null) {
            throw new BusinessException("配置Key已存在");
        }

        // 更新字段
        config.setConfigKey(dto.getConfigKey());
        config.setConfigName(dto.getConfigName());
        config.setStorageType(dto.getStorageType());
        config.setEndpoint(dto.getEndpoint());
        config.setRegion(dto.getRegion());
        config.setAccessKey(dto.getAccessKey());
        config.setBucket(dto.getBucket());
        config.setBasePath(dto.getBasePath());
        config.setDomain(dto.getDomain());
        config.setRemark(dto.getRemark());
        
        // SecretKey只有传入时才更新
        if (StringUtils.hasText(dto.getSecretKey())) {
            config.setSecretKey(dto.getSecretKey());
        }

        storageConfigMapper.update(config);
        log.info("更新存储配置: {}", dto.getConfigKey());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysStorageConfig config = storageConfigMapper.selectOneById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        if (config.getIsDefault() == 1) {
            throw new BusinessException("默认配置不能删除");
        }
        storageConfigMapper.deleteById(id);
        log.info("删除存储配置: {}", config.getConfigKey());
    }

    @Override
    @Transactional
    public void setDefault(Long id) {
        SysStorageConfig config = storageConfigMapper.selectOneById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        if (config.getState() != 1) {
            throw new BusinessException("只有启用的配置才能设为默认");
        }

        // 取消原来的默认
        storageConfigMapper.updateByQuery(
            new SysStorageConfig() {{ setIsDefault(0); }},
            QueryWrapper.create().where(SYS_STORAGE_CONFIG.IS_DEFAULT.eq(1))
        );

        // 设置新默认
        config.setIsDefault(1);
        storageConfigMapper.update(config);
        log.info("设置默认存储配置: {}", config.getConfigKey());
    }

    @Override
    @Transactional
    public void updateState(Long id, Integer state) {
        SysStorageConfig config = storageConfigMapper.selectOneById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        if (state == 0 && config.getIsDefault() == 1) {
            throw new BusinessException("默认配置不能禁用");
        }
        config.setState(state);
        storageConfigMapper.update(config);
        log.info("更新存储配置状态: {} -> {}", config.getConfigKey(), state);
    }

    @Override
    public boolean testConnection(Long id) {
        SysStorageConfig config = storageConfigMapper.selectOneById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        
        // 根据存储类型测试连接
        String type = config.getStorageType();
        try {
            switch (type) {
                case "local":
                    return testLocalStorage(config);
                case "aliyun_oss":
                    return testAliyunOss(config);
                case "minio":
                    return testMinio(config);
                case "tencent_cos":
                    return testTencentCos(config);
                default:
                    throw new BusinessException("不支持的存储类型: " + type);
            }
        } catch (Exception e) {
            log.error("测试存储连接失败: {}", e.getMessage(), e);
            throw new BusinessException("连接测试失败: " + e.getMessage());
        }
    }

    private boolean testLocalStorage(SysStorageConfig config) {
        java.io.File dir = new java.io.File(config.getBasePath());
        if (!dir.exists()) {
            return dir.mkdirs();
        }
        return dir.canWrite();
    }

    private boolean testAliyunOss(SysStorageConfig config) {
        // 简单的配置完整性检查
        if (!StringUtils.hasText(config.getEndpoint()) ||
            !StringUtils.hasText(config.getAccessKey()) ||
            !StringUtils.hasText(config.getSecretKey()) ||
            !StringUtils.hasText(config.getBucket())) {
            throw new BusinessException("阿里云OSS配置不完整");
        }
        // 实际连接测试需要引入SDK，这里只做配置检查
        return true;
    }

    private boolean testMinio(SysStorageConfig config) {
        if (!StringUtils.hasText(config.getEndpoint()) ||
            !StringUtils.hasText(config.getAccessKey()) ||
            !StringUtils.hasText(config.getSecretKey()) ||
            !StringUtils.hasText(config.getBucket())) {
            throw new BusinessException("MinIO配置不完整");
        }
        return true;
    }

    private boolean testTencentCos(SysStorageConfig config) {
        if (!StringUtils.hasText(config.getRegion()) ||
            !StringUtils.hasText(config.getAccessKey()) ||
            !StringUtils.hasText(config.getSecretKey()) ||
            !StringUtils.hasText(config.getBucket())) {
            throw new BusinessException("腾讯云COS配置不完整");
        }
        return true;
    }

    private StorageConfigVO toVO(SysStorageConfig config) {
        StorageConfigVO vo = BeanExUtils.convert(config, StorageConfigVO.class);
        // 脱敏处理AccessKey
        if (StringUtils.hasText(config.getAccessKey()) && config.getAccessKey().length() > 8) {
            String ak = config.getAccessKey();
            vo.setAccessKey(ak.substring(0, 4) + "****" + ak.substring(ak.length() - 4));
        }
        // 设置存储类型名称
        vo.setStorageTypeName(STORAGE_TYPE_NAMES.getOrDefault(config.getStorageType(), config.getStorageType()));
        return vo;
    }
}
