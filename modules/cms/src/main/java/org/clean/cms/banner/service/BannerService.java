package org.clean.cms.banner.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.banner.entity.Banner;

import java.util.List;

public interface BannerService {

    Page<Banner> pageBanner(Page<Banner> page);

    List<Banner> listByType(String type);

    void saveBanner(Banner banner);

    void deleteBanner(Long id);
}
