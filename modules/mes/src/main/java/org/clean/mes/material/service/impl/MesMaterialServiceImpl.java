package org.clean.mes.material.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.material.dto.MesMaterialSaveDTO;
import org.clean.mes.material.entity.MesMaterial;
import org.clean.mes.material.mapper.MesMaterialMapper;
import org.clean.mes.material.query.MesMaterialQuery;
import org.clean.mes.material.service.MesMaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.mes.material.entity.table.MesMaterialTableDef.MES_MATERIAL;

@Service
@RequiredArgsConstructor
public class MesMaterialServiceImpl implements MesMaterialService {

    private final MesMaterialMapper materialMapper;

    @Override
    public Page<MesMaterial> page(Page<MesMaterial> page, MesMaterialQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_MATERIAL)
                .where(MES_MATERIAL.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getMaterialCode())) {
            qw.and(MES_MATERIAL.MATERIAL_CODE.like(query.getMaterialCode()));
        }
        if (StrUtil.isNotBlank(query.getMaterialName())) {
            qw.and(MES_MATERIAL.MATERIAL_NAME.like(query.getMaterialName()));
        }
        if (StrUtil.isNotBlank(query.getMaterialType())) {
            qw.and(MES_MATERIAL.MATERIAL_TYPE.eq(query.getMaterialType()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_MATERIAL.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_MATERIAL.CREATE_TIME.desc());
        return materialMapper.paginate(page, qw);
    }

    @Override
    public List<MesMaterial> list(MesMaterialQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_MATERIAL)
                .where(MES_MATERIAL.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getMaterialCode())) {
            qw.and(MES_MATERIAL.MATERIAL_CODE.like(query.getMaterialCode()));
        }
        if (StrUtil.isNotBlank(query.getMaterialName())) {
            qw.and(MES_MATERIAL.MATERIAL_NAME.like(query.getMaterialName()));
        }
        if (StrUtil.isNotBlank(query.getMaterialType())) {
            qw.and(MES_MATERIAL.MATERIAL_TYPE.eq(query.getMaterialType()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_MATERIAL.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_MATERIAL.CREATE_TIME.desc());
        return materialMapper.selectListByQuery(qw);
    }

    @Override
    public MesMaterial getById(Serializable id) {
        return materialMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(MesMaterialSaveDTO dto) {
        MesMaterial material = new MesMaterial();
        BeanUtil.copyProperties(dto, material);

        if (material.getStatus() == null) {
            material.setStatus(1);
        }
        if (material.getCreateTime() == null) {
            material.setCreateTime(LocalDateTime.now());
        }

        materialMapper.insert(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MesMaterialSaveDTO dto) {
        MesMaterial material = materialMapper.selectOneById(dto.getId());
        if (material == null) {
            throw new RuntimeException("物料不存在");
        }

        BeanUtil.copyProperties(dto, material);
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.update(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        materialMapper.deleteById(id);
    }
}
