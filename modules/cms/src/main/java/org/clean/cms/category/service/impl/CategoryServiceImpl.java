package org.clean.cms.category.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.category.dto.CategoryModifyDTO;
import org.clean.cms.category.dto.CategorySaveDTO;
import org.clean.cms.category.entity.Category;
import org.clean.cms.category.mapper.CategoryMapper;
import org.clean.cms.category.query.CategoryPageQuery;
import org.clean.cms.category.service.CategoryService;
import org.clean.cms.category.vo.CategoryVO;
import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.clean.cms.category.entity.table.CategoryTableDef.CATEGORY;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public Page<CategoryVO> pageCategory(Page<CategoryVO> page, CategoryPageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(CATEGORY.ALL_COLUMNS)
                .from(CATEGORY)
                .where(CATEGORY.NAME.like(query.getName()))
                .and(CATEGORY.CODE.like(query.getCode()))
                .and(CATEGORY.PARENT_ID.eq(query.getParentId()))
                .and(CATEGORY.STATUS.eq(query.getStatus()))
                .orderBy(CATEGORY.SORT_ORDER.desc(), CATEGORY.CREATE_TIME.desc());

        return categoryMapper.paginateAs(page, queryWrapper, CategoryVO.class);
    }

    @Override
    public Iterable<CategoryVO> listCategory(CategoryPageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(CATEGORY.ALL_COLUMNS)
                .from(CATEGORY)
                .where(CATEGORY.NAME.like(query.getName()))
                .and(CATEGORY.CODE.like(query.getCode()))
                .and(CATEGORY.PARENT_ID.eq(query.getParentId()))
                .and(CATEGORY.STATUS.eq(query.getStatus()))
                .orderBy(CATEGORY.SORT_ORDER.desc(), CATEGORY.CREATE_TIME.desc());

        return categoryMapper.selectListByQueryAs(queryWrapper, CategoryVO.class);
    }

    @Override
    public CategoryVO getCategoryById(Long id) {
        Category category = categoryMapper.selectOneById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        CategoryVO categoryVO = BeanUtil.copyProperties(category, CategoryVO.class);
        // 设置状态名称
        categoryVO.setStatusName(category.getStatus() == 1 ? "启用" : "禁用");
        // 设置父级分类名称
        if (category.getParentId() != null && category.getParentId() > 0) {
            Category parent = categoryMapper.selectOneById(category.getParentId());
            if (parent != null) {
                categoryVO.setParentName(parent.getName());
            }
        }
        return categoryVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCategory(CategorySaveDTO saveDTO) {
        // 检查编码是否已存在
        if (checkCodeExists(saveDTO.getCode(), null)) {
            throw new BusinessException("分类编码已存在");
        }
        Category category = BeanUtil.copyProperties(saveDTO, Category.class);
        // 设置层级
        if (saveDTO.getParentId() != null && saveDTO.getParentId() > 0) {
            Category parent = categoryMapper.selectOneById(saveDTO.getParentId());
            if (parent != null) {
                category.setLevel(parent.getLevel() + 1);
            }
        } else {
            category.setLevel(1);
        }
        categoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(CategoryModifyDTO modifyDTO) {
        // 检查分类是否存在
        Category existing = categoryMapper.selectOneById(modifyDTO.getId());
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查编码是否已存在
        if (checkCodeExists(modifyDTO.getCode(), modifyDTO.getId())) {
            throw new BusinessException("分类编码已存在");
        }

        BeanUtil.copyProperties(modifyDTO, existing);
        // 设置层级
        if (modifyDTO.getParentId() != null && modifyDTO.getParentId() > 0) {
            Category parent = categoryMapper.selectOneById(modifyDTO.getParentId());
            if (parent != null) {
                existing.setLevel(parent.getLevel() + 1);
            }
        } else {
            existing.setLevel(1);
        }
        existing.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectOneById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        // 检查是否有子分类
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(CATEGORY.ID)
                .from(CATEGORY)
                .where(CATEGORY.PARENT_ID.eq(id));
        long childCount = categoryMapper.selectCountByQuery(queryWrapper);
        if (childCount > 0) {
            throw new BusinessException("该分类下存在子分类，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        Category category = categoryMapper.selectOneById(id);
        category.setStatus(state);
        category.updateById();
    }

    @Override
    public boolean checkCodeExists(String code, Long excludeId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(CATEGORY.ID)
                .from(CATEGORY)
                .where(CATEGORY.CODE.eq(code))
                .and(CATEGORY.ID.ne(excludeId));
        return categoryMapper.selectCountByQuery(queryWrapper) > 0;
    }
}