package org.clean.system.wechat.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryCondition;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import org.clean.common.exception.BusinessException;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.entity.SysUserSocial;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.mapper.SysUserSocialMapper;
import org.clean.system.wechat.dto.WeChatFanRemarkDTO;
import org.clean.system.wechat.dto.WeChatFanTagDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatFan;
import org.clean.system.wechat.mapper.SysWechatFanMapper;
import org.clean.system.wechat.vo.WeChatFanOptionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.mybatisflex.core.query.QueryMethods.column;

@Service
@RequiredArgsConstructor
public class WeChatFanService {

    private static final int BATCH_SIZE = 100;

    private final SysWechatFanMapper fanMapper;
    private final SysUserSocialMapper userSocialMapper;
    private final SysUserMapper userMapper;
    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public Page<SysWechatFan> page(Integer pageNumber, Integer pageSize, Long accountId,
                                   String nickname, String openId, Integer subscribeStatus) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysWechatFan::getAccountId, accountId)
                .like(SysWechatFan::getNickname, nickname, StringUtils.hasText(nickname))
                .eq(SysWechatFan::getOpenId, openId, StringUtils.hasText(openId))
                .eq(SysWechatFan::getSubscribeStatus, subscribeStatus, subscribeStatus != null)
                .orderBy(SysWechatFan::getSubscribeTime, false);
        return fanMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }

    /**
     * 消息发送时的接收人选项：已关注粉丝，并关联已绑定公众号的系统用户。
     */
    public Page<WeChatFanOptionVO> pageOptions(Integer pageNumber, Integer pageSize, Long accountId, String keyword) {
        SysWechatAccount account = accountService.getById(accountId);
        List<String> userMatchedOpenIds = searchSystemUserOpenIds(account.getAppId(), keyword);

        QueryWrapper query = QueryWrapper.create()
                .eq(SysWechatFan::getAccountId, accountId)
                .eq(SysWechatFan::getSubscribeStatus, 1)
                .orderBy(SysWechatFan::getSubscribeTime, false);
        if (StringUtils.hasText(keyword)) {
            QueryCondition condition = column("nickname").like(keyword)
                    .or(column("open_id").like(keyword))
                    .or(column("remark").like(keyword));
            if (!userMatchedOpenIds.isEmpty()) {
                condition = condition.or(column("open_id").in(userMatchedOpenIds));
            }
            query.and(condition);
        }

        Page<SysWechatFan> fanPage = fanMapper.paginate(new Page<>(pageNumber, pageSize), query);
        List<SysWechatFan> fans = fanPage.getRecords();
        if (fans == null || fans.isEmpty()) {
            return new Page<>(new ArrayList<>(), fanPage.getPageNumber(), fanPage.getPageSize(), fanPage.getTotalRow());
        }

        List<String> openIds = fans.stream().map(SysWechatFan::getOpenId).filter(StringUtils::hasText).toList();
        Map<String, SysUserSocial> socialMap = userSocialMapper.selectListByQuery(QueryWrapper.create()
                        .eq(SysUserSocial::getAppId, account.getAppId())
                        .in(SysUserSocial::getOpenId, openIds))
                .stream()
                .collect(Collectors.toMap(SysUserSocial::getOpenId, Function.identity(), (a, b) -> a));
        Map<Long, SysUser> userMap = socialMap.isEmpty() ? Map.of()
                : userMapper.selectListByIds(socialMap.values().stream()
                        .map(SysUserSocial::getUserId).filter(Objects::nonNull).distinct().toList())
                .stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

        List<WeChatFanOptionVO> options = fans.stream().map(fan -> {
            WeChatFanOptionVO vo = new WeChatFanOptionVO();
            vo.setOpenId(fan.getOpenId());
            vo.setNickname(fan.getNickname());
            vo.setAvatar(fan.getAvatar());
            vo.setRemark(fan.getRemark());
            vo.setSubscribeStatus(fan.getSubscribeStatus());
            vo.setSubscribeTime(fan.getSubscribeTime());
            SysUserSocial social = socialMap.get(fan.getOpenId());
            SysUser user = social == null ? null : userMap.get(social.getUserId());
            vo.setBound(user != null);
            if (user != null) {
                vo.setUserId(user.getId());
                vo.setUsername(user.getUsername());
                vo.setRealName(user.getRealName());
                vo.setPhone(user.getPhone());
            }
            return vo;
        }).toList();
        return new Page<>(options, fanPage.getPageNumber(), fanPage.getPageSize(), fanPage.getTotalRow());
    }

    /**
     * 按用户名/姓名/手机号搜索已绑定公众号的系统用户，返回对应 openId。
     */
    private List<String> searchSystemUserOpenIds(String appId, String keyword) {
        if (!StringUtils.hasText(keyword) || !StringUtils.hasText(appId)) {
            return new ArrayList<>();
        }
        List<Long> userIds = userMapper.selectListByQuery(QueryWrapper.create()
                        .and(column("username").like(keyword)
                                .or(column("real_name").like(keyword))
                                .or(column("phone").like(keyword)))
                        .limit(200))
                .stream().map(SysUser::getId).toList();
        if (userIds.isEmpty()) {
            return new ArrayList<>();
        }
        return userSocialMapper.selectListByQuery(QueryWrapper.create()
                        .eq(SysUserSocial::getAppId, appId)
                        .in(SysUserSocial::getUserId, userIds))
                .stream()
                .map(SysUserSocial::getOpenId)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    /**
     * 全量同步粉丝。微信接口分页返回 openid，再批量拉取详情。
     */
    @Transactional(rollbackFor = Exception.class)
    public int sync(Long accountId) {
        SysWechatAccount account = accountService.getById(accountId);
        String nextOpenId = null;
        int total = 0;
        int page = 0;
        while (page++ < 1000) {
            WxMpUserList userPage = apiClient.getUserPage(account, nextOpenId);
            List<String> openIds = userPage.getOpenids();
            if (openIds == null || openIds.isEmpty()) {
                break;
            }
            List<String> batch = new ArrayList<>();
            for (String openId : openIds) {
                batch.add(openId);
                if (batch.size() == BATCH_SIZE) {
                    total += syncBatch(account, batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                total += syncBatch(account, batch);
            }
            String next = userPage.getNextOpenid();
            if (!StringUtils.hasText(next) || next.equals(nextOpenId)) {
                break;
            }
            nextOpenId = next;
        }
        return total;
    }

    private int syncBatch(SysWechatAccount account, List<String> openIds) {
        List<WxMpUser> users = apiClient.batchGetUserInfo(account, openIds);
        if (users == null || users.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (WxMpUser user : users) {
            String openId = user.getOpenId();
            if (!StringUtils.hasText(openId)) {
                continue;
            }
            SysWechatFan fan = fanMapper.selectOneByQuery(QueryWrapper.create()
                    .eq(SysWechatFan::getAccountId, account.getId())
                    .eq(SysWechatFan::getOpenId, openId));
            if (fan == null) {
                fan = new SysWechatFan();
                fan.setAccountId(account.getId());
                fan.setOpenId(openId);
            }
            // 微信新版用户信息接口不再返回昵称/头像，空值不要覆盖已有数据
            if (StringUtils.hasText(user.getUnionId())) {
                fan.setUnionId(user.getUnionId());
            }
            if (StringUtils.hasText(user.getNickname())) {
                fan.setNickname(user.getNickname());
            }
            if (StringUtils.hasText(user.getHeadImgUrl())) {
                fan.setAvatar(user.getHeadImgUrl());
            }
            if (StringUtils.hasText(user.getLanguage())) {
                fan.setLanguage(user.getLanguage());
            }
            fan.setSubscribeStatus(Boolean.TRUE.equals(user.getSubscribe()) ? 1 : 0);
            Long subscribeTime = user.getSubscribeTime();
            if (subscribeTime != null && subscribeTime > 0) {
                fan.setSubscribeTime(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(subscribeTime), ZoneId.systemDefault()));
            }
            Long[] tagIds = user.getTagIds();
            if (tagIds != null) {
                fan.setTagIds(tagIds.length == 0 ? ""
                        : Arrays.stream(tagIds).map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(""));
            }
            if (fan.getId() == null) {
                fanMapper.insert(fan);
            } else {
                fanMapper.update(fan);
            }
            count++;
        }
        return count;
    }

    public void updateRemark(WeChatFanRemarkDTO dto) {
        SysWechatFan fan = fanMapper.selectOneById(dto.getId());
        if (fan == null) {
            throw new BusinessException("粉丝不存在");
        }
        SysWechatAccount account = accountService.getById(fan.getAccountId());
        apiClient.updateRemark(account, fan.getOpenId(), dto.getRemark());
        fan.setRemark(dto.getRemark());
        fanMapper.update(fan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchTag(WeChatFanTagDTO dto) {
        if (dto.getAccountId() == null || dto.getOpenIds() == null || dto.getOpenIds().isEmpty()
                || (dto.getTagIds() == null && dto.getTagId() == null)) {
            throw new BusinessException("参数不完整");
        }
        SysWechatAccount account = accountService.getById(dto.getAccountId());
        Map<Long, List<String>> addMap = new LinkedHashMap<>();
        Map<Long, List<String>> removeMap = new LinkedHashMap<>();
        Map<String, SysWechatFan> fans = new LinkedHashMap<>();
        Map<String, Set<Long>> desiredMap = new LinkedHashMap<>();

        for (String openId : dto.getOpenIds()) {
            SysWechatFan fan = fanMapper.selectOneByQuery(QueryWrapper.create()
                    .eq(SysWechatFan::getAccountId, dto.getAccountId())
                    .eq(SysWechatFan::getOpenId, openId));
            if (fan == null) {
                continue;
            }
            Set<Long> current = parseTagIds(fan.getTagIds());
            Set<Long> desired = dto.getTagIds() != null
                    ? new LinkedHashSet<>(dto.getTagIds())
                    : new LinkedHashSet<>(current);
            if (dto.getTagIds() == null) {
                boolean tagging = dto.getTagging() == null || dto.getTagging();
                if (tagging) {
                    desired.add(dto.getTagId());
                } else {
                    desired.remove(dto.getTagId());
                }
            }
            for (Long tagId : desired) {
                if (!current.contains(tagId)) {
                    addMap.computeIfAbsent(tagId, key -> new ArrayList<>()).add(openId);
                }
            }
            for (Long tagId : current) {
                if (!desired.contains(tagId)) {
                    removeMap.computeIfAbsent(tagId, key -> new ArrayList<>()).add(openId);
                }
            }
            fans.put(openId, fan);
            desiredMap.put(openId, desired);
        }

        addMap.forEach((tagId, openIds) -> apiClient.batchTagging(account, openIds, tagId, true));
        removeMap.forEach((tagId, openIds) -> apiClient.batchTagging(account, openIds, tagId, false));

        desiredMap.forEach((openId, desired) -> {
            SysWechatFan fan = fans.get(openId);
            if (fan == null) {
                return;
            }
            String tagIds = desired.stream().map(String::valueOf).collect(Collectors.joining(","));
            fan.setTagIds(tagIds);
            fanMapper.update(fan);
        });
    }

    private Set<Long> parseTagIds(String value) {
        Set<Long> result = new LinkedHashSet<>();
        if (!StringUtils.hasText(value)) {
            return result;
        }
        for (String part : value.split(",")) {
            if (StringUtils.hasText(part)) {
                try {
                    result.add(Long.valueOf(part.trim()));
                } catch (NumberFormatException ignored) {
                    // 忽略历史脏数据
                }
            }
        }
        return result;
    }
}
