package org.clean.system.export.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.export.entity.SysExportTemplate;
import org.clean.system.export.mapper.SysExportTemplateMapper;
import org.clean.system.export.service.SysExportTemplateService;
import org.clean.system.export.vo.ExportColumnConfig;
import org.clean.system.export.vo.ExportTemplateVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysExportTemplateServiceImpl implements SysExportTemplateService {

    private final SysExportTemplateMapper templateMapper;

    @Override
    public List<ExportTemplateVO> listByModule(String moduleType, Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysExportTemplate::getModuleType).eq(moduleType)
                .and(SysExportTemplate::getUserId).eq(userId)
                .orderBy(SysExportTemplate::getIsDefault, false)
                .orderBy(SysExportTemplate::getCreateTime, false);

        List<SysExportTemplate> list = templateMapper.selectListByQuery(wrapper);
        return list.stream().map(this::toVO).toList();
    }

    @Override
    public ExportTemplateVO getById(Long id) {
        SysExportTemplate entity = templateMapper.selectOneById(id);
        return entity != null ? toVO(entity) : null;
    }

    @Override
    public ExportTemplateVO getDefaultTemplate(String moduleType, Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysExportTemplate::getModuleType).eq(moduleType)
                .and(SysExportTemplate::getUserId).eq(userId)
                .and(SysExportTemplate::getIsDefault).eq(1);
        SysExportTemplate entity = templateMapper.selectOneByQuery(wrapper);
        if (entity == null) {
            wrapper = QueryWrapper.create()
                    .where(SysExportTemplate::getModuleType).eq(moduleType)
                    .and(SysExportTemplate::getIsDefault).eq(1);
            entity = templateMapper.selectOneByQuery(wrapper);
        }
        return entity != null ? toVO(entity) : null;
    }

    @Override
    public Long saveOrUpdate(ExportTemplateVO vo) {
        SysExportTemplate entity = toEntity(vo);
        entity.setColumnConfig(JSON.toJSONString(vo.getColumnConfig()));
        if (vo.getId() != null) {
            templateMapper.update(entity);
            return vo.getId();
        } else {
            Long userId = getCurrentUserId();
            entity.setUserId(userId);
            long count = templateMapper.selectCountByQuery(QueryWrapper.create()
                    .where(SysExportTemplate::getModuleType).eq(vo.getModuleType())
                    .and(SysExportTemplate::getUserId).eq(userId));
            if (count == 0) {
                entity.setIsDefault(1);
            }
            templateMapper.insert(entity);
            return entity.getId();
        }
    }

    @Override
    public void delete(Long id) {
        templateMapper.deleteById(id);
    }

    @Override
    public void setDefault(Long id, String moduleType, Long userId) {
        UpdateChain.of(SysExportTemplate.class)
                .set(SysExportTemplate::getIsDefault, 0)
                .where(SysExportTemplate::getModuleType).eq(moduleType)
                .and(SysExportTemplate::getUserId).eq(userId)
                .update();

        UpdateChain.of(SysExportTemplate.class)
                .set(SysExportTemplate::getIsDefault, 1)
                .where(SysExportTemplate::getId).eq(id)
                .update();
    }

    @Override
    public List<ExportColumnConfig> getAvailableColumns(String moduleType) {
        return switch (moduleType) {
            case "user" -> getUserExportColumns();
            default -> new ArrayList<>();
        };
    }

    private List<ExportColumnConfig> getUserExportColumns() {
        List<ExportColumnConfig> columns = new ArrayList<>();
        columns.add(createColumn("id", "用户ID", 80));
        columns.add(createColumn("username", "用户名", 100));
        columns.add(createColumn("nickname", "昵称", 100));
        columns.add(createColumn("realName", "真实姓名", 100));
        columns.add(createColumn("phone", "手机号", 120));
        columns.add(createColumn("email", "邮箱", 150));
        columns.add(createColumn("state", "状态", 80, "STATE"));
        columns.add(createColumn("createTime", "创建时间", 150));
        return columns;
    }

    private ExportColumnConfig createColumn(String field, String title, Integer width) {
        return createColumn(field, title, width, null);
    }

    private ExportColumnConfig createColumn(String field, String title, Integer width, String dict) {
        ExportColumnConfig config = new ExportColumnConfig();
        config.setField(field);
        config.setTitle(title);
        config.setWidth(width);
        config.setDict(dict);
        return config;
    }

    private ExportTemplateVO toVO(SysExportTemplate entity) {
        ExportTemplateVO vo = new ExportTemplateVO();
        vo.setId(entity.getId());
        vo.setTemplateName(entity.getTemplateName());
        vo.setModuleType(entity.getModuleType());
        vo.setUserId(entity.getUserId());
        vo.setIsDefault(entity.getIsDefault());
        vo.setColumnConfig(JSON.parseArray(entity.getColumnConfig(), ExportColumnConfig.class));
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }

    private SysExportTemplate toEntity(ExportTemplateVO vo) {
        SysExportTemplate entity = new SysExportTemplate();
        entity.setId(vo.getId());
        entity.setTemplateName(vo.getTemplateName());
        entity.setModuleType(vo.getModuleType());
        entity.setUserId(vo.getUserId());
        entity.setIsDefault(vo.getIsDefault());
        return entity;
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }
}
