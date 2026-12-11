package org.clean.cms.page.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.page.entity.CmsPage;
import org.clean.cms.page.mapper.CmsPageMapper;
import org.clean.cms.page.service.CmsPageService;
import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.clean.cms.page.entity.table.CmsPageTableDef.CMS_PAGE;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsPageServiceImpl implements CmsPageService {

    private final CmsPageMapper cmsPageMapper;

    @Override
    public Page<CmsPage> pageCmsPage(Page<CmsPage> page, String title, Integer status) {
        QueryWrapper qw = QueryWrapper.create().orderBy(CMS_PAGE.SORT_ORDER.asc());
        if (title != null && !title.isEmpty()) qw.and(CMS_PAGE.TITLE.like(title));
        if (status != null) qw.and(CMS_PAGE.STATUS.eq(status));
        return cmsPageMapper.paginate(page, qw);
    }

    @Override
    public CmsPage getBySlug(String slug) {
        return CmsPage.create().where(CMS_PAGE.SLUG.eq(slug)).and(CMS_PAGE.STATUS.eq(1)).one();
    }

    @Override
    public CmsPage getById(Long id) {
        return cmsPageMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCmsPage(CmsPage cmsPage) {
        if (cmsPage.getId() != null) {
            cmsPage.updateById();
        } else {
            cmsPageMapper.insert(cmsPage);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCmsPage(Long id) {
        if (cmsPageMapper.selectOneById(id) == null) throw new BusinessException("页面不存在");
        cmsPageMapper.deleteById(id);
    }
}
