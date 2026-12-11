package org.clean.cms.banner.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.banner.entity.Banner;
import org.clean.cms.banner.mapper.BannerMapper;
import org.clean.cms.banner.service.BannerService;
import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.clean.cms.banner.entity.table.BannerTableDef.BANNER;

@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public Page<Banner> pageBanner(Page<Banner> page) {
        return bannerMapper.paginate(page,
                QueryWrapper.create().orderBy(BANNER.SORT_ORDER.asc()));
    }

    @Override
    public List<Banner> listByType(String type) {
        return Banner.create()
                .where(BANNER.STATUS.eq(1))
                .and(BANNER.TYPE.eq(type))
                .orderBy(BANNER.SORT_ORDER.asc())
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBanner(Banner banner) {
        if (banner.getId() != null) {
            banner.updateById();
        } else {
            bannerMapper.insert(banner);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBanner(Long id) {
        Banner banner = bannerMapper.selectOneById(id);
        if (banner == null) {
            throw new BusinessException("Banner不存在");
        }
        bannerMapper.deleteById(id);
    }
}
