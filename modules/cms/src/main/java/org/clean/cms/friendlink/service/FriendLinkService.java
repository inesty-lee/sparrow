package org.clean.cms.friendlink.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.cms.friendlink.entity.FriendLink;

import java.util.List;

public interface FriendLinkService {
    Page<FriendLink> pageFriendLink(Page<FriendLink> page, String name, Integer status);
    List<FriendLink> listEnabled();
    void saveFriendLink(FriendLink friendLink);
    void deleteFriendLink(Long id);
}
