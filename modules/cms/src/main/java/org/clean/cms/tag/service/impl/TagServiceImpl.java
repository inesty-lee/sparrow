package org.clean.cms.tag.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.tag.dto.TagModifyDTO;
import org.clean.cms.tag.dto.TagSaveDTO;
import org.clean.cms.tag.entity.Tag;
import org.clean.cms.tag.mapper.TagMapper;
import org.clean.cms.tag.query.TagPageQuery;
import org.clean.cms.tag.service.TagService;
import org.clean.cms.tag.vo.TagVO;
import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.clean.cms.tag.entity.table.TagTableDef.TAG;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;

    @Override
    public Page<TagVO> pageTag(Page<TagVO> page, TagPageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(TAG.ALL_COLUMNS)
                .from(TAG)
                .where(TAG.NAME.like(query.getName()))
                .and(TAG.CODE.like(query.getCode()))
                .and(TAG.STATUS.eq(query.getStatus()))
                .orderBy(TAG.SORT_ORDER.desc(), TAG.CREATE_TIME.desc());

        return tagMapper.paginateAs(page, queryWrapper, TagVO.class);
    }

    @Override
    public Iterable<TagVO> listTag(TagPageQuery query) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(TAG.ALL_COLUMNS)
                .from(TAG)
                .where(TAG.NAME.like(query.getName()))
                .and(TAG.CODE.like(query.getCode()))
                .and(TAG.STATUS.eq(query.getStatus()))
                .orderBy(TAG.SORT_ORDER.desc(), TAG.CREATE_TIME.desc());

        return tagMapper.selectListByQueryAs(queryWrapper, TagVO.class);
    }

    @Override
    public TagVO getTagById(Long id) {
        Tag tag = tagMapper.selectOneById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        TagVO tagVO = BeanUtil.copyProperties(tag, TagVO.class);
        // 设置状态名称
        tagVO.setStatusName(tag.getStatus() == 1 ? "启用" : "禁用");
        return tagVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTag(TagSaveDTO saveDTO) {
        // 检查编码是否已存在
        if (checkCodeExists(saveDTO.getCode(), null)) {
            throw new BusinessException("标签编码已存在");
        }

        Tag tag = BeanUtil.copyProperties(saveDTO, Tag.class);
        tagMapper.insert(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(TagModifyDTO modifyDTO) {
        // 检查标签是否存在
        Tag existing = tagMapper.selectOneById(modifyDTO.getId());
        if (existing == null) {
            throw new BusinessException("标签不存在");
        }
        // 检查编码是否已存在
        if (checkCodeExists(modifyDTO.getCode(), modifyDTO.getId())) {
            throw new BusinessException("标签编码已存在");
        }
        BeanUtil.copyProperties(modifyDTO, existing);
        existing.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectOneById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        tagMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long id, Integer state) {
        Tag temp = tagMapper.selectOneById(id);
        if (temp == null) {
            throw new BusinessException("标签不存在");
        }
        temp.setStatus(state);
        temp.updateById();
    }

    @Override
    public boolean checkCodeExists(String code, Long excludeId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(TAG.ID)
                .from(TAG)
                .where(TAG.CODE.eq(code))
                .and(TAG.ID.ne(excludeId));
        return tagMapper.selectCountByQuery(queryWrapper) > 0;
    }
}