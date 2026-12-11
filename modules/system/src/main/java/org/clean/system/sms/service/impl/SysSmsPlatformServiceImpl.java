package org.clean.system.sms.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.sms.dto.SmsPlatformDTO;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.clean.system.sms.mapper.SysSmsPlatformMapper;
import org.clean.system.sms.mapper.SysSmsTemplateMapper;
import org.clean.system.sms.provider.SmsProviderFactory;
import org.clean.system.sms.service.SysSmsPlatformService;
import org.clean.system.sms.support.SmsSecretCipher;
import org.clean.system.sms.vo.SmsPlatformVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysSmsPlatformServiceImpl implements SysSmsPlatformService {

    private final SysSmsPlatformMapper platformMapper;
    private final SysSmsTemplateMapper templateMapper;
    private final SmsProviderFactory providerFactory;
    private final SmsSecretCipher secretCipher;

    @Override
    public List<SmsPlatformVO> list() {
        List<SysSmsPlatform> platforms = platformMapper.selectListByQuery(
                QueryWrapper.create()
                        .orderBy(SysSmsPlatform::getIsDefault, false)
                        .orderBy(SysSmsPlatform::getId, false)
        );
        return platforms.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public SmsPlatformVO getById(Long id) {
        return toVO(requirePlatform(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SmsPlatformDTO dto) {
        validate(dto, true);
        if (countByName(dto.getName(), null) > 0) {
            throw new BusinessException("配置名称已存在");
        }
        boolean first = platformMapper.selectCountByQuery(QueryWrapper.create()) == 0;

        SysSmsPlatform platform = new SysSmsPlatform();
        copy(platform, dto);
        platform.setAccessKeySecret(secretCipher.encrypt(dto.getAccessKeySecret()));
        platform.setState(dto.getState() == null ? 1 : dto.getState());
        platform.setIsDefault(first ? 1 : 0);
        platformMapper.insert(platform);
        log.info("新增短信平台配置：{}（{}）", platform.getName(), platform.getProvider());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SmsPlatformDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("配置ID不能为空");
        }
        SysSmsPlatform platform = requirePlatform(dto.getId());
        validate(dto, false);
        if (countByName(dto.getName(), dto.getId()) > 0) {
            throw new BusinessException("配置名称已存在");
        }

        copy(platform, dto);
        if (StringUtils.hasText(dto.getAccessKeySecret())) {
            platform.setAccessKeySecret(secretCipher.encrypt(dto.getAccessKeySecret()));
        }
        if (dto.getState() != null) {
            platform.setState(dto.getState());
            if (dto.getState() == 0) {
                platform.setIsDefault(0);
            }
        }
        platformMapper.update(platform);
        log.info("更新短信平台配置：{}（{}）", platform.getName(), platform.getProvider());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysSmsPlatform platform = requirePlatform(id);
        if (Integer.valueOf(1).equals(platform.getIsDefault())) {
            throw new BusinessException("默认短信平台不能删除，请先设置其他默认平台");
        }
        Long templateCount = templateMapper.selectCountByQuery(
                QueryWrapper.create().where(SysSmsTemplate::getPlatformId).eq(id)
        );
        if (templateCount != null && templateCount > 0) {
            throw new BusinessException("该平台下还有短信模板，不能删除");
        }
        platformMapper.deleteById(id);
        log.info("删除短信平台配置：{}", platform.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        SysSmsPlatform platform = requirePlatform(id);
        if (!Integer.valueOf(1).equals(platform.getState())) {
            throw new BusinessException("只有启用的平台才能设为默认");
        }
        SysSmsPlatform update = new SysSmsPlatform();
        update.setIsDefault(0);
        platformMapper.updateByQuery(update,
                QueryWrapper.create().where(SysSmsPlatform::getIsDefault).eq(1));

        platform.setIsDefault(1);
        platformMapper.update(platform);
        log.info("设置默认短信平台：{}", platform.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        if (state == null || (state != 0 && state != 1)) {
            throw new BusinessException("状态值不正确");
        }
        SysSmsPlatform platform = requirePlatform(id);
        platform.setState(state);
        if (state == 0) {
            platform.setIsDefault(0);
        }
        platformMapper.update(platform);
        log.info("更新短信平台状态：{} -> {}", platform.getName(), state);
    }

    @Override
    public SysSmsPlatform getEnabledById(Long id) {
        SysSmsPlatform platform = platformMapper.selectOneByQuery(
                QueryWrapper.create()
                        .where(SysSmsPlatform::getId).eq(id)
                        .and(SysSmsPlatform::getState).eq(1)
        );
        if (platform == null) {
            throw new BusinessException("短信平台不存在或已禁用");
        }
        return platform;
    }

    @Override
    public List<SysSmsPlatform> listEnabled() {
        return platformMapper.selectListByQuery(
                QueryWrapper.create()
                        .where(SysSmsPlatform::getState).eq(1)
                        .orderBy(SysSmsPlatform::getIsDefault, false)
                        .orderBy(SysSmsPlatform::getId, false)
        );
    }

    private SysSmsPlatform requirePlatform(Long id) {
        SysSmsPlatform platform = platformMapper.selectOneById(id);
        if (platform == null) {
            throw new BusinessException("短信平台配置不存在");
        }
        return platform;
    }

    private long countByName(String name, Long excludeId) {
        QueryWrapper query = QueryWrapper.create().where(SysSmsPlatform::getName).eq(name);
        if (excludeId != null) {
            query.and(SysSmsPlatform::getId).ne(excludeId);
        }
        Long count = platformMapper.selectCountByQuery(query);
        return count == null ? 0 : count;
    }

    private void validate(SmsPlatformDTO dto, boolean requireSecret) {
        if (!providerFactory.supports(dto.getProvider())) {
            throw new BusinessException("不支持的短信平台：" + dto.getProvider());
        }
        if ("tencent".equals(dto.getProvider()) && !StringUtils.hasText(dto.getAppId())) {
            throw new BusinessException("腾讯云短信必须填写 SmsSdkAppId");
        }
        if (requireSecret && !StringUtils.hasText(dto.getAccessKeySecret())) {
            throw new BusinessException("请输入 AccessKeySecret/SecretKey");
        }
    }

    private void copy(SysSmsPlatform platform, SmsPlatformDTO dto) {
        platform.setName(dto.getName());
        platform.setProvider(dto.getProvider());
        platform.setAccessKeyId(dto.getAccessKeyId());
        platform.setSignName(dto.getSignName());
        platform.setAppId(dto.getAppId());
        platform.setRegion(dto.getRegion());
        platform.setRemark(dto.getRemark());
    }

    private SmsPlatformVO toVO(SysSmsPlatform platform) {
        SmsPlatformVO vo = new SmsPlatformVO();
        vo.setId(platform.getId());
        vo.setName(platform.getName());
        vo.setProvider(platform.getProvider());
        vo.setProviderName("aliyun".equals(platform.getProvider()) ? "阿里云" : "腾讯云");
        vo.setAccessKeyId(platform.getAccessKeyId());
        vo.setSignName(platform.getSignName());
        vo.setAppId(platform.getAppId());
        vo.setRegion(platform.getRegion());
        vo.setIsDefault(platform.getIsDefault());
        vo.setState(platform.getState());
        vo.setRemark(platform.getRemark());
        vo.setSecretConfigured(StringUtils.hasText(platform.getAccessKeySecret()));
        vo.setCreateTime(platform.getCreateTime());
        return vo;
    }
}
