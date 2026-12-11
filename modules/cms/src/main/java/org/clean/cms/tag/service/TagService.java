package org.clean.cms.tag.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.tag.dto.TagModifyDTO;
import org.clean.cms.tag.dto.TagSaveDTO;
import org.clean.cms.tag.query.TagPageQuery;
import org.clean.cms.tag.vo.TagVO;

public interface TagService {

    /**
     * 分页查询标签
     */
    Page<TagVO> pageTag(Page<TagVO> page, TagPageQuery query);

    /**
     * 列表查询标签
     */
    Iterable<TagVO> listTag(TagPageQuery query);

    /**
     * 根据ID获取标签详情
     */
    TagVO getTagById(Long id);

    /**
     * 保存标签
     */
    void saveTag(TagSaveDTO saveDTO);

    /**
     * 更新标签
     */
    void updateTag(TagModifyDTO modifyDTO);

    /**
     * 删除标签
     */
    void deleteTag(Long id);

    /**
     * 更新标签状态
     */
    void updateState(Long id, Integer state);

    /**
     * 检查标签编码是否存在
     */
    boolean checkCodeExists(String code, Long excludeId);
}