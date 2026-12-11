package org.clean.system.config.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.config.entity.SysConfig;
import org.clean.system.config.mapper.SysConfigMapper;
import org.clean.system.config.service.SysConfigService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl implements SysConfigService {

    private final SysConfigMapper configMapper;

    @Override
    public Page<SysConfig> page(Page<SysConfig> page, String keyword) {
        QueryWrapper wrapper = QueryWrapper.create().orderBy(SysConfig::getId, true);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(SysConfig::getConfigName).like(keyword)
                    .or(SysConfig::getConfigKey).like(keyword);
        }
        return configMapper.paginate(page, wrapper);
    }

    @Override
    public String getValue(String key, String defaultValue) {
        SysConfig config = configMapper.selectOneByQuery(QueryWrapper.create()
                .where(SysConfig::getConfigKey).eq(key));
        return config != null && StringUtils.hasText(config.getConfigValue())
                ? config.getConfigValue() : defaultValue;
    }

    @Override
    public void save(SysConfig config) {
        checkKeyUnique(config.getConfigKey(), null);
        configMapper.insert(config);
        log.info("新增系统参数：{} ({})", config.getConfigName(), config.getConfigKey());
    }

    @Override
    public void update(SysConfig config) {
        SysConfig exist = configMapper.selectOneById(config.getId());
        if (exist == null) {
            throw new BusinessException("参数不存在");
        }
        // key 修改时校验唯一（排除自身）
        if (!exist.getConfigKey().equals(config.getConfigKey())) {
            checkKeyUnique(config.getConfigKey(), config.getId());
        }
        exist.setConfigName(config.getConfigName());
        exist.setConfigKey(config.getConfigKey());
        exist.setConfigValue(config.getConfigValue());
        exist.setRemark(config.getRemark());
        configMapper.update(exist);
        log.info("修改系统参数：{} ({})", exist.getConfigName(), exist.getConfigKey());
    }

    @Override
    public void delete(Long id) {
        SysConfig exist = configMapper.selectOneById(id);
        if (exist == null) {
            throw new BusinessException("参数不存在");
        }
        configMapper.deleteById(id);
        log.info("删除系统参数：{} ({})", exist.getConfigName(), exist.getConfigKey());
    }

    private void checkKeyUnique(String configKey, Long excludeId) {
        if (!StringUtils.hasText(configKey)) {
            throw new BusinessException("请输入参数键");
        }
        QueryWrapper wrapper = QueryWrapper.create().where(SysConfig::getConfigKey).eq(configKey);
        if (excludeId != null) {
            wrapper.and(SysConfig::getId).ne(excludeId);
        }
        if (configMapper.selectCountByQuery(wrapper) > 0) {
            throw new BusinessException("参数键已存在：" + configKey);
        }
    }
}
