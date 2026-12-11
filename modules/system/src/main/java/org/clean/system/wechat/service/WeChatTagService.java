package org.clean.system.wechat.service;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.mp.bean.tag.WxUserTag;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatTag;
import org.clean.system.wechat.mapper.SysWechatTagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeChatTagService {

    private final SysWechatTagMapper tagMapper;
    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public List<SysWechatTag> list(Long accountId) {
        return tagMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysWechatTag::getAccountId, accountId)
                .orderBy(SysWechatTag::getTagId, true));
    }

    @Transactional(rollbackFor = Exception.class)
    public int sync(Long accountId) {
        SysWechatAccount account = accountService.getById(accountId);
        List<WxUserTag> tags = apiClient.getTags(account);
        if (tags == null) {
            return 0;
        }
        int count = 0;
        for (WxUserTag item : tags) {
            Long tagId = item.getId();
            String name = item.getName();
            Integer fanCount = item.getCount();
            if (tagId == null) {
                continue;
            }
            SysWechatTag tag = tagMapper.selectOneByQuery(QueryWrapper.create()
                    .eq(SysWechatTag::getAccountId, accountId)
                    .eq(SysWechatTag::getTagId, tagId));
            if (tag == null) {
                tag = new SysWechatTag();
                tag.setAccountId(accountId);
                tag.setTagId(tagId);
                tag.setName(name);
                tag.setFanCount(fanCount == null ? 0 : fanCount);
                tagMapper.insert(tag);
            } else {
                tag.setName(name);
                tag.setFanCount(fanCount == null ? 0 : fanCount);
                tagMapper.update(tag);
            }
            count++;
        }
        return count;
    }

    public SysWechatTag create(Long accountId, String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("标签名称不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        WxUserTag wxTag = apiClient.createTag(account, name);
        if (wxTag == null || wxTag.getId() == null) {
            throw new BusinessException("创建微信标签失败");
        }
        SysWechatTag tag = new SysWechatTag();
        tag.setAccountId(accountId);
        tag.setTagId(wxTag.getId());
        tag.setName(wxTag.getName());
        tag.setFanCount(0);
        tagMapper.insert(tag);
        return tag;
    }

    public void update(Long accountId, Long tagId, String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("标签名称不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        apiClient.updateTag(account, tagId, name);
        SysWechatTag tag = tagMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysWechatTag::getAccountId, accountId)
                .eq(SysWechatTag::getTagId, tagId));
        if (tag != null) {
            tag.setName(name);
            tagMapper.update(tag);
        }
    }

    public void delete(Long accountId, Long tagId) {
        SysWechatAccount account = accountService.getById(accountId);
        apiClient.deleteTag(account, tagId);
        tagMapper.physicalDeleteByAccountAndTag(accountId, tagId);
    }
}
