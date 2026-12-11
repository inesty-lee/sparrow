package org.clean.system.post.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.utils.BeanExUtils;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.post.dto.PostModifyDTO;
import org.clean.system.post.dto.PostSaveDTO;
import org.clean.system.post.entity.SysPost;
import org.clean.system.post.mapper.SysPostMapper;
import org.clean.system.post.query.PostPageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysPostServiceImpl implements SysPostService {

    private final SysPostMapper sysPostMapper;

    @Override
    public Page<SysPost> pagePost(Page<SysPost> postPage, PostPageQuery postPageQuery) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysPost::getPostName).like(postPageQuery.getPostName())
                .and(SysPost::getPostCode).like(postPageQuery.getPostCode())
                .and(SysPost::getStatus).eq(postPageQuery.getStatus())
                .orderBy(SysPost::getSort, true);
        return sysPostMapper.paginate(postPage, query);
    }

    @Override
    public List<SysPost> listPost(PostPageQuery postPageQuery) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysPost::getPostName).like(postPageQuery.getPostName())
                .and(SysPost::getPostCode).like(postPageQuery.getPostCode())
                .and(SysPost::getStatus).eq(postPageQuery.getStatus())
                .orderBy(SysPost::getSort, true);
        return sysPostMapper.selectListByQuery(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePost(PostSaveDTO postSaveDTO) {
        SysPost post = BeanExUtils.convert(postSaveDTO, SysPost.class);
        // 校验岗位编码在当前租户内唯一（MyBatis-Flex 租户插件会自动附加 tenant_id 过滤条件）
        checkPostCodeUnique(post.getPostCode(), null);
        sysPostMapper.insert(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePost(PostModifyDTO postModifyDTO) {
        SysPost existPost = sysPostMapper.selectOneById(postModifyDTO.getId());
        if (existPost == null) {
            throw ExceptionUtil.bizException("岗位不存在", postModifyDTO.getId());
        }
        BeanExUtils.convert(postModifyDTO, existPost);
        // 校验岗位编码在当前租户内唯一（排除自身）
        checkPostCodeUnique(existPost.getPostCode(), existPost.getId());
        sysPostMapper.update(existPost);
    }

    /**
     * 校验岗位编码在当前租户内是否唯一
     *
     * @param postCode 岗位编码
     * @param excludeId 需要排除的岗位ID（更新时传自身ID，新增时传 null）
     */
    private void checkPostCodeUnique(String postCode, Long excludeId) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysPost::getPostCode).eq(postCode);
        if (excludeId != null) {
            query.and(SysPost::getId).ne(excludeId);
        }
        SysPost existPost = sysPostMapper.selectOneByQuery(query);
        if (existPost != null) {
            throw ExceptionUtil.bizException("岗位编码已存在，请重新输入");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Serializable serializableId) {
        SysPost post = sysPostMapper.selectOneById(serializableId);
        if (post == null) {
            throw ExceptionUtil.bizException("岗位不存在", serializableId);
        }
        sysPostMapper.delete(post);
    }

}
