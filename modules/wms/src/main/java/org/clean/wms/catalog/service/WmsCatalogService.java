package org.clean.wms.catalog.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.wms.catalog.vo.CatalogCategoryVO;
import org.clean.wms.catalog.vo.CatalogProductDetailVO;
import org.clean.wms.catalog.vo.CatalogProductVO;
import org.clean.wms.product.entity.WmsCategory;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.entity.WmsUnit;
import org.clean.wms.product.mapper.WmsCategoryMapper;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.product.mapper.WmsUnitMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;

/**
 * 对外商品展示：只读取已上架（status = 1）的商品，并裁剪内部字段。
 */
@Service
@RequiredArgsConstructor
public class WmsCatalogService {

    private final WmsProductMapper productMapper;
    private final WmsCategoryMapper categoryMapper;
    private final WmsUnitMapper unitMapper;

    public Page<CatalogProductVO> pageProducts(int pageNumber, int pageSize, Long categoryId, String keyword) {
        DataPermissionContextHolder.setSkip(true);
        try {
            QueryWrapper query = QueryWrapper.create()
                    .from(WMS_PRODUCT)
                    .where(WMS_PRODUCT.STATUS.eq(1));
            if (categoryId != null) {
                query.and(WMS_PRODUCT.CATEGORY_ID.eq(categoryId));
            }
            if (StringUtils.hasText(keyword)) {
                query.and(WMS_PRODUCT.NAME.like(keyword)
                        .or(WMS_PRODUCT.CODE.like(keyword)));
            }
            query.orderBy(WMS_PRODUCT.SORT.desc(), WMS_PRODUCT.CREATE_TIME.desc());

            Page<WmsProduct> page = productMapper.paginate(new Page<>(pageNumber, pageSize), query);
            List<CatalogProductVO> records = page.getRecords().stream().map(this::toListVO).toList();
            return new Page<>(records, page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    public CatalogProductDetailVO getProduct(Long id) {
        if (id == null) {
            throw new BusinessException("商品ID不能为空");
        }
        DataPermissionContextHolder.setSkip(true);
        try {
            WmsProduct product = productMapper.selectOneByQuery(QueryWrapper.create()
                    .from(WMS_PRODUCT)
                    .where(WMS_PRODUCT.ID.eq(id))
                    .and(WMS_PRODUCT.STATUS.eq(1)));
            if (product == null) {
                throw new BusinessException("商品不存在或已下架");
            }
            CatalogProductDetailVO vo = new CatalogProductDetailVO();
            copyBase(product, vo);
            vo.setDetail(product.getDetail());
            vo.setImages(parseImages(product.getImages()));
            if (product.getCategoryId() != null) {
                WmsCategory category = categoryMapper.selectOneById(product.getCategoryId());
                vo.setCategoryName(category == null ? null : category.getName());
            }
            if (product.getUnitId() != null) {
                WmsUnit unit = unitMapper.selectOneById(product.getUnitId());
                vo.setUnitName(unit == null ? null : unit.getName());
            }
            return vo;
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    public List<CatalogCategoryVO> listCategories() {
        DataPermissionContextHolder.setSkip(true);
        try {
            return categoryMapper.selectListByQuery(QueryWrapper.create()
                            .eq(WmsCategory::getStatus, 1)
                            .orderBy(WmsCategory::getSort, true))
                    .stream()
                    .map(category -> {
                        CatalogCategoryVO vo = new CatalogCategoryVO();
                        vo.setId(category.getId());
                        vo.setName(category.getName());
                        vo.setParentId(category.getParentId());
                        vo.setSort(category.getSort());
                        return vo;
                    })
                    .toList();
        } finally {
            DataPermissionContextHolder.clearSkip();
        }
    }

    private CatalogProductVO toListVO(WmsProduct product) {
        CatalogProductVO vo = new CatalogProductVO();
        copyBase(product, vo);
        return vo;
    }

    private void copyBase(WmsProduct product, CatalogProductVO vo) {
        vo.setId(product.getId());
        vo.setPid(product.getPid());
        vo.setName(product.getName());
        vo.setSpec(product.getSpec());
        vo.setModel(product.getModel());
        vo.setColor(product.getColor());
        vo.setPrice(product.getPrice());
        vo.setImageUrl(product.getImageUrl());
        vo.setCategoryId(product.getCategoryId());
        vo.setDescription(product.getDescription());
        vo.setSort(product.getSort());
    }

    private List<String> parseImages(String images) {
        if (!StringUtils.hasText(images)) {
            return List.of();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }
}
