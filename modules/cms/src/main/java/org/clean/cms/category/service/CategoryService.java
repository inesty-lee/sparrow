package org.clean.cms.category.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.category.dto.CategoryModifyDTO;
import org.clean.cms.category.dto.CategorySaveDTO;
import org.clean.cms.category.query.CategoryPageQuery;
import org.clean.cms.category.vo.CategoryVO;

public interface CategoryService {

    /**
     * 分页查询分类
     */
    Page<CategoryVO> pageCategory(Page<CategoryVO> page, CategoryPageQuery query);

    /**
     * 列表查询分类
     */
    Iterable<CategoryVO> listCategory(CategoryPageQuery query);

    /**
     * 根据ID获取分类详情
     */
    CategoryVO getCategoryById(Long id);

    /**
     * 保存分类
     */
    void saveCategory(CategorySaveDTO saveDTO);

    /**
     * 更新分类
     */
    void updateCategory(CategoryModifyDTO modifyDTO);

    /**
     * 删除分类
     */
    void deleteCategory(Long id);

    /**
     * 更新分类状态
     */
    void updateState(Long id, Integer state);

    /**
     * 检查分类编码是否存在
     */
    boolean checkCodeExists(String code, Long excludeId);
}