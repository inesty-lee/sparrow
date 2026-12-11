package org.clean.cms.page.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.page.entity.CmsPage;

public interface CmsPageService {
    Page<CmsPage> pageCmsPage(Page<CmsPage> page, String title, Integer status);
    CmsPage getBySlug(String slug);
    CmsPage getById(Long id);
    void saveCmsPage(CmsPage cmsPage);
    void deleteCmsPage(Long id);
}
