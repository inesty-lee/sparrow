package org.clean.wms.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.product.dto.WmsCategorySaveDTO;
import org.clean.wms.product.entity.WmsCategory;
import org.clean.wms.product.mapper.WmsCategoryMapper;
import org.clean.wms.product.query.WmsCategoryQuery;
import org.clean.wms.product.service.WmsCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.product.entity.table.WmsCategoryTableDef.WMS_CATEGORY;

@Service
@RequiredArgsConstructor
public class WmsCategoryServiceImpl implements WmsCategoryService {

    private final WmsCategoryMapper categoryMapper;

    @Override
    public Page<WmsCategory> page(Page<WmsCategory> page, WmsCategoryQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_CATEGORY)
                .where(WMS_CATEGORY.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_CATEGORY.NAME.like(query.getName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_CATEGORY.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_CATEGORY.SORT.asc(), WMS_CATEGORY.CREATE_TIME.desc());
        return categoryMapper.paginate(page, qw);
    }

    @Override
    public List<WmsCategory> list(WmsCategoryQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_CATEGORY)
                .where(WMS_CATEGORY.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_CATEGORY.NAME.like(query.getName()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_CATEGORY.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_CATEGORY.SORT.asc(), WMS_CATEGORY.CREATE_TIME.desc());
        return categoryMapper.selectListByQuery(qw);
    }

    @Override
    public WmsCategory getById(Serializable id) {
        return categoryMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsCategorySaveDTO dto) {
        WmsCategory category = new WmsCategory();
        BeanUtil.copyProperties(dto, category);

        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getCreateTime() == null) {
            category.setCreateTime(LocalDateTime.now());
        }

        categoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsCategorySaveDTO dto) {
        WmsCategory category = categoryMapper.selectOneById(dto.getId());
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        BeanUtil.copyProperties(dto, category);
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.update(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        categoryMapper.deleteById(id);
    }
}
