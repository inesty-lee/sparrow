package org.clean.wms.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.product.dto.WmsProductSaveDTO;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.product.query.WmsProductQuery;
import org.clean.wms.product.service.WmsProductService;
import org.clean.wms.product.vo.WmsProductVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.product.entity.table.WmsCategoryTableDef.WMS_CATEGORY;
import static org.clean.wms.product.entity.table.WmsUnitTableDef.WMS_UNIT;

@Service
@RequiredArgsConstructor
public class WmsProductServiceImpl implements WmsProductService {

    private final WmsProductMapper productMapper;

    @Override
    public Page<WmsProductVO> page(Page<WmsProductVO> page, WmsProductQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_PRODUCT.ALL_COLUMNS,
                        WMS_CATEGORY.NAME.as("categoryName"),
                        WMS_UNIT.NAME.as("unitName")
                )
                .from(WMS_PRODUCT)
                .leftJoin(WMS_CATEGORY).on(WMS_PRODUCT.CATEGORY_ID.eq(WMS_CATEGORY.ID))
                .leftJoin(WMS_UNIT).on(WMS_PRODUCT.UNIT_ID.eq(WMS_UNIT.ID))
                .where(WMS_PRODUCT.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getKeyword())) {
            qw.and(WMS_PRODUCT.NAME.like(query.getKeyword())
                    .or(WMS_PRODUCT.CODE.like(query.getKeyword())));
        }
        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_PRODUCT.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_PRODUCT.CODE.like(query.getCode()));
        }
        if (query.getCategoryId() != null) {
            qw.and(WMS_PRODUCT.CATEGORY_ID.eq(query.getCategoryId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_PRODUCT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_PRODUCT.CREATE_TIME.desc());
        return productMapper.paginateAs(page.getPageNumber(), page.getPageSize(), qw, WmsProductVO.class);
    }

    @Override
    public List<WmsProduct> list(WmsProductQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_PRODUCT)
                .where(WMS_PRODUCT.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getName())) {
            qw.and(WMS_PRODUCT.NAME.like(query.getName()));
        }
        if (StrUtil.isNotBlank(query.getCode())) {
            qw.and(WMS_PRODUCT.CODE.like(query.getCode()));
        }
        if (query.getCategoryId() != null) {
            qw.and(WMS_PRODUCT.CATEGORY_ID.eq(query.getCategoryId()));
        }
        if (query.getStatus() != null) {
            qw.and(WMS_PRODUCT.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(WMS_PRODUCT.CREATE_TIME.desc());
        return productMapper.selectListByQuery(qw);
    }

    @Override
    public WmsProduct getById(Serializable id) {
        return productMapper.selectOneById(id);
    }

    @Override
    public WmsProduct getByPid(String pid) {
        return productMapper.selectOneByCondition(WMS_PRODUCT.PID.eq(pid));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WmsProductSaveDTO dto) {
        WmsProduct product = new WmsProduct();
        BeanUtil.copyProperties(dto, product);

        product.setPid(IdUtil.fastSimpleUUID());

        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getCreateTime() == null) {
            product.setCreateTime(LocalDateTime.now());
        }

        productMapper.insert(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WmsProductSaveDTO dto) {
        WmsProduct product = productMapper.selectOneById(dto.getId());
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }

        BeanUtil.copyProperties(dto, product);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.update(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        productMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id) {
        WmsProduct product = productMapper.selectOneById(id);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }
        product.setStatus(product.getStatus() == 1 ? 0 : 1);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.update(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Long id) {
        WmsProduct product = productMapper.selectOneById(id);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }
        product.setStatus(1);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.update(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long id) {
        WmsProduct product = productMapper.selectOneById(id);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }
        product.setStatus(0);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.update(product);
    }
}
