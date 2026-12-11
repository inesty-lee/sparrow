package org.clean.system.sms.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.system.sms.dto.SmsTemplateDTO;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.clean.system.sms.mapper.SysSmsPlatformMapper;
import org.clean.system.sms.mapper.SysSmsTemplateMapper;
import org.clean.system.sms.service.SysSmsTemplateService;
import org.clean.system.sms.vo.SmsTemplateVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysSmsTemplateServiceImpl implements SysSmsTemplateService {

    private final SysSmsTemplateMapper templateMapper;
    private final SysSmsPlatformMapper platformMapper;

    @Override
    public List<SmsTemplateVO> list(Long platformId, String scene, Integer state) {
        QueryWrapper query = QueryWrapper.create();
        if (platformId != null) {
            query.and(SysSmsTemplate::getPlatformId).eq(platformId);
        }
        if (StringUtils.hasText(scene)) {
            query.and(SysSmsTemplate::getScene).eq(normalizeScene(scene));
        }
        if (state != null) {
            query.and(SysSmsTemplate::getState).eq(state);
        }
        query.orderBy(SysSmsTemplate::getId, false);

        Map<Long, SysSmsPlatform> platformMap = platformMapper.selectAll().stream()
                .collect(Collectors.toMap(SysSmsPlatform::getId, Function.identity()));
        return templateMapper.selectListByQuery(query).stream()
                .map(template -> toVO(template, platformMap.get(template.getPlatformId())))
                .collect(Collectors.toList());
    }

    @Override
    public SmsTemplateVO getById(Long id) {
        SysSmsTemplate template = getEntityById(id);
        SysSmsPlatform platform = platformMapper.selectOneById(template.getPlatformId());
        return toVO(template, platform);
    }

    @Override
    public SysSmsTemplate getEntityById(Long id) {
        SysSmsTemplate template = templateMapper.selectOneById(id);
        if (template == null) {
            throw new BusinessException("短信模板不存在");
        }
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SmsTemplateDTO dto) {
        dto.setScene(normalizeScene(dto.getScene()));
        requirePlatform(dto.getPlatformId());
        if (countBySceneAndPlatform(dto.getScene(), dto.getPlatformId(), null) > 0) {
            throw new BusinessException("该平台下已存在相同场景的模板");
        }
        SysSmsTemplate template = new SysSmsTemplate();
        copy(template, dto);
        template.setState(dto.getState() == null ? 1 : dto.getState());
        templateMapper.insert(template);
        log.info("新增短信模板：scene={}, platformId={}", template.getScene(), template.getPlatformId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SmsTemplateDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("模板ID不能为空");
        }
        SysSmsTemplate template = getEntityById(dto.getId());
        dto.setScene(normalizeScene(dto.getScene()));
        requirePlatform(dto.getPlatformId());
        if (countBySceneAndPlatform(dto.getScene(), dto.getPlatformId(), dto.getId()) > 0) {
            throw new BusinessException("该平台下已存在相同场景的模板");
        }
        copy(template, dto);
        if (dto.getState() != null) {
            template.setState(dto.getState());
        }
        templateMapper.update(template);
        log.info("更新短信模板：scene={}, platformId={}", template.getScene(), template.getPlatformId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysSmsTemplate template = getEntityById(id);
        templateMapper.deleteById(id);
        log.info("删除短信模板：scene={}, platformId={}", template.getScene(), template.getPlatformId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        if (state == null || (state != 0 && state != 1)) {
            throw new BusinessException("状态值不正确");
        }
        SysSmsTemplate template = getEntityById(id);
        template.setState(state);
        templateMapper.update(template);
        log.info("更新短信模板状态：id={} -> {}", id, state);
    }

    @Override
    public List<SysSmsTemplate> listEnabledByScene(String scene) {
        return templateMapper.selectListByQuery(
                QueryWrapper.create()
                        .where(SysSmsTemplate::getScene).eq(normalizeScene(scene))
                        .and(SysSmsTemplate::getState).eq(1)
                        .orderBy(SysSmsTemplate::getId, false)
        );
    }

    private void requirePlatform(Long platformId) {
        if (platformMapper.selectOneById(platformId) == null) {
            throw new BusinessException("短信平台不存在");
        }
    }

    private long countBySceneAndPlatform(String scene, Long platformId, Long excludeId) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysSmsTemplate::getScene).eq(scene)
                .and(SysSmsTemplate::getPlatformId).eq(platformId);
        if (excludeId != null) {
            query.and(SysSmsTemplate::getId).ne(excludeId);
        }
        Long count = templateMapper.selectCountByQuery(query);
        return count == null ? 0 : count;
    }

    private void copy(SysSmsTemplate template, SmsTemplateDTO dto) {
        template.setScene(dto.getScene());
        template.setPlatformId(dto.getPlatformId());
        template.setTemplateCode(dto.getTemplateCode());
        template.setSignName(dto.getSignName());
        template.setContent(dto.getContent());
        template.setParamNames(dto.getParamNames());
        template.setRemark(dto.getRemark());
    }

    private String normalizeScene(String scene) {
        return scene == null ? null : scene.trim().toUpperCase(Locale.ROOT);
    }

    private SmsTemplateVO toVO(SysSmsTemplate template, SysSmsPlatform platform) {
        SmsTemplateVO vo = new SmsTemplateVO();
        vo.setId(template.getId());
        vo.setScene(template.getScene());
        vo.setPlatformId(template.getPlatformId());
        vo.setPlatformName(platform == null ? null : platform.getName());
        vo.setProvider(platform == null ? null : platform.getProvider());
        vo.setTemplateCode(template.getTemplateCode());
        vo.setSignName(template.getSignName());
        vo.setContent(template.getContent());
        vo.setParamNames(template.getParamNames());
        vo.setState(template.getState());
        vo.setRemark(template.getRemark());
        vo.setCreateTime(template.getCreateTime());
        return vo;
    }
}
