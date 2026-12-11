package org.clean.cms.friendlink.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.cms.friendlink.entity.FriendLink;
import org.clean.cms.friendlink.mapper.FriendLinkMapper;
import org.clean.cms.friendlink.service.FriendLinkService;
import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.clean.cms.friendlink.entity.table.FriendLinkTableDef.FRIEND_LINK;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendLinkServiceImpl implements FriendLinkService {

    private final FriendLinkMapper friendLinkMapper;

    @Override
    public Page<FriendLink> pageFriendLink(Page<FriendLink> page, String name, Integer status) {
        QueryWrapper qw = QueryWrapper.create().orderBy(FRIEND_LINK.SORT_ORDER.asc());
        if (name != null && !name.isEmpty()) qw.and(FRIEND_LINK.NAME.like(name));
        if (status != null) qw.and(FRIEND_LINK.STATUS.eq(status));
        return friendLinkMapper.paginate(page, qw);
    }

    @Override
    public List<FriendLink> listEnabled() {
        return FriendLink.create()
                .where(FRIEND_LINK.STATUS.eq(1))
                .orderBy(FRIEND_LINK.SORT_ORDER.asc())
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveFriendLink(FriendLink friendLink) {
        if (friendLink.getId() != null) {
            friendLink.updateById();
        } else {
            friendLinkMapper.insert(friendLink);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFriendLink(Long id) {
        FriendLink link = friendLinkMapper.selectOneById(id);
        if (link == null) throw new BusinessException("友情链接不存在");
        friendLinkMapper.deleteById(id);
    }
}
