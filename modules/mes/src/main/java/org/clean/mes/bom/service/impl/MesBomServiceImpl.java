package org.clean.mes.bom.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.bom.dto.MesBomMaterialDTO;
import org.clean.mes.bom.dto.MesBomSaveDTO;
import org.clean.mes.bom.entity.MesBom;
import org.clean.mes.bom.entity.MesBomMaterial;
import org.clean.mes.bom.mapper.MesBomMapper;
import org.clean.mes.bom.mapper.MesBomMaterialMapper;
import org.clean.mes.bom.query.MesBomQuery;
import org.clean.mes.bom.service.MesBomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.mes.bom.entity.table.MesBomMaterialTableDef.MES_BOM_MATERIAL;
import static org.clean.mes.bom.entity.table.MesBomTableDef.MES_BOM;

@Service
@RequiredArgsConstructor
public class MesBomServiceImpl implements MesBomService {

    private final MesBomMapper bomMapper;
    private final MesBomMaterialMapper bomMaterialMapper;

    @Override
    public Page<MesBom> page(Page<MesBom> page, MesBomQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_BOM)
                .where(MES_BOM.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getBomCode())) {
            qw.and(MES_BOM.BOM_CODE.like(query.getBomCode()));
        }
        if (StrUtil.isNotBlank(query.getBomName())) {
            qw.and(MES_BOM.BOM_NAME.like(query.getBomName()));
        }
        if (query.getProductId() != null) {
            qw.and(MES_BOM.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_BOM.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_BOM.CREATE_TIME.desc());
        return bomMapper.paginate(page, qw);
    }

    @Override
    public List<MesBom> list(MesBomQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_BOM)
                .where(MES_BOM.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getBomCode())) {
            qw.and(MES_BOM.BOM_CODE.like(query.getBomCode()));
        }
        if (StrUtil.isNotBlank(query.getBomName())) {
            qw.and(MES_BOM.BOM_NAME.like(query.getBomName()));
        }
        if (query.getProductId() != null) {
            qw.and(MES_BOM.PRODUCT_ID.eq(query.getProductId()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_BOM.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_BOM.CREATE_TIME.desc());
        return bomMapper.selectListByQuery(qw);
    }

    @Override
    public MesBom getById(Serializable id) {
        return bomMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(MesBomSaveDTO dto) {
        MesBom bom = new MesBom();
        BeanUtil.copyProperties(dto, bom);

        if (bom.getStatus() == null) {
            bom.setStatus(1);
        }
        if (bom.getCreateTime() == null) {
            bom.setCreateTime(LocalDateTime.now());
        }

        bomMapper.insert(bom);

        if (dto.getMaterials() != null && !dto.getMaterials().isEmpty()) {
            for (MesBomMaterialDTO materialDTO : dto.getMaterials()) {
                MesBomMaterial material = new MesBomMaterial();
                BeanUtil.copyProperties(materialDTO, material);
                material.setBomId(bom.getId());
                material.setCreateTime(LocalDateTime.now());
                bomMaterialMapper.insert(material);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MesBomSaveDTO dto) {
        MesBom bom = bomMapper.selectOneById(dto.getId());
        if (bom == null) {
            throw new RuntimeException("BOM不存在");
        }

        BeanUtil.copyProperties(dto, bom);
        bom.setUpdateTime(LocalDateTime.now());
        bomMapper.update(bom);

        bomMaterialMapper.deleteByQuery(QueryWrapper.create()
                .from(MES_BOM_MATERIAL)
                .where(MES_BOM_MATERIAL.BOM_ID.eq(dto.getId())));

        if (dto.getMaterials() != null && !dto.getMaterials().isEmpty()) {
            for (MesBomMaterialDTO materialDTO : dto.getMaterials()) {
                MesBomMaterial material = new MesBomMaterial();
                BeanUtil.copyProperties(materialDTO, material);
                material.setBomId(dto.getId());
                material.setCreateTime(LocalDateTime.now());
                bomMaterialMapper.insert(material);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        bomMaterialMapper.deleteByQuery(QueryWrapper.create()
                .from(MES_BOM_MATERIAL)
                .where(MES_BOM_MATERIAL.BOM_ID.eq(id)));
        bomMapper.deleteById(id);
    }

    @Override
    public List<MesBomMaterial> getMaterials(Serializable bomId) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_BOM_MATERIAL)
                .where(MES_BOM_MATERIAL.BOM_ID.eq(bomId))
                .orderBy(MES_BOM_MATERIAL.SORT.asc(), MES_BOM_MATERIAL.CREATE_TIME.desc());
        return bomMaterialMapper.selectListByQuery(qw);
    }
}
