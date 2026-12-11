package org.clean.system.wechat.service;

import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.wechat.dto.WeChatMenuSaveDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatMenu;
import org.clean.system.wechat.mapper.SysWechatMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WeChatMenuService {

    private final SysWechatMenuMapper menuMapper;
    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public List<SysWechatMenu> list(Long accountId) {
        return menuMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysWechatMenu::getAccountId, accountId)
                .orderBy(SysWechatMenu::getParentId, true)
                .orderBy(SysWechatMenu::getSort, true)
                .orderBy(SysWechatMenu::getId, true));
    }

    public SysWechatMenu save(WeChatMenuSaveDTO dto) {
        if (dto.getAccountId() == null) {
            throw new BusinessException("请选择微信应用");
        }
        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException("菜单名称不能为空");
        }
        SysWechatMenu menu = BeanExUtils.convert(dto, SysWechatMenu.class);
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getSort() == null) {
            menu.setSort(0);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getMenuType() == null) {
            menu.setMenuType("click");
        }
        if (menu.getId() == null) {
            menuMapper.insert(menu);
        } else {
            SysWechatMenu old = menuMapper.selectOneById(menu.getId());
            if (old == null) {
                throw new BusinessException("菜单不存在");
            }
            // 乐观锁更新必须携带数据库中的版本号
            menu.setVersion(old.getVersion());
            menuMapper.update(menu);
        }
        return menu;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        menuMapper.deleteByQuery(QueryWrapper.create().eq(SysWechatMenu::getParentId, id));
        menuMapper.deleteById(id);
    }

    public JSONObject publish(Long accountId) {
        SysWechatAccount account = accountService.getById(accountId);
        Map<String, Object> menu = buildMenu(accountId);
        JSONObject result = apiClient.createMenu(account, menu);
        return result;
    }

    public JSONObject remote(Long accountId) {
        return apiClient.getMenu(accountService.getById(accountId));
    }

    /**
     * 用公众号线上菜单覆盖本地菜单，用于误操作后恢复数据。
     */
    @Transactional(rollbackFor = Exception.class)
    public int syncFromRemote(Long accountId) {
        SysWechatAccount account = accountService.getById(accountId);
        WxMpMenu remote = apiClient.getRemoteMenu(account);
        List<WxMenuButton> buttons = null;
        if (remote != null && remote.getMenu() != null) {
            buttons = remote.getMenu().getButtons();
        }
        if (CollectionUtils.isEmpty(buttons) && remote != null
                && !CollectionUtils.isEmpty(remote.getConditionalMenu())) {
            buttons = remote.getConditionalMenu().get(0).getButtons();
        }
        if (CollectionUtils.isEmpty(buttons)) {
            throw new BusinessException("线上没有菜单可同步");
        }
        menuMapper.physicalDeleteByAccountId(accountId);
        int count = 0;
        int topSort = 0;
        for (WxMenuButton button : buttons) {
            SysWechatMenu top = convertButton(button, accountId, 0L, topSort++);
            menuMapper.insert(top);
            count++;
            List<WxMenuButton> subButtons = button.getSubButtons();
            if (!CollectionUtils.isEmpty(subButtons)) {
                int subSort = 0;
                for (WxMenuButton sub : subButtons) {
                    menuMapper.insert(convertButton(sub, accountId, top.getId(), subSort++));
                    count++;
                }
            }
        }
        return count;
    }

    private SysWechatMenu convertButton(WxMenuButton button, Long accountId, Long parentId, int sort) {
        SysWechatMenu menu = new SysWechatMenu();
        menu.setAccountId(accountId);
        menu.setParentId(parentId);
        menu.setName(button.getName());
        menu.setMenuType(StringUtils.hasText(button.getType()) ? button.getType() : "click");
        menu.setMenuKey(button.getKey());
        menu.setUrl(button.getUrl());
        menu.setAppId(button.getAppId());
        menu.setPagePath(button.getPagePath());
        menu.setMediaId(button.getMediaId());
        menu.setArticleId(button.getArticleId());
        menu.setSort(sort);
        menu.setStatus(1);
        return menu;
    }

    public Map<String, Object> buildMenu(Long accountId) {
        List<SysWechatMenu> all = list(accountId);
        List<SysWechatMenu> top = all.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .filter(m -> m.getStatus() == null || m.getStatus() == 1)
                .toList();
        if (top.isEmpty()) {
            throw new BusinessException("菜单不能为空");
        }
        if (top.size() > 3) {
            throw new BusinessException("一级菜单最多3个");
        }
        List<Map<String, Object>> buttons = new ArrayList<>();
        for (SysWechatMenu item : top) {
            List<SysWechatMenu> children = all.stream()
                    .filter(m -> item.getId().equals(m.getParentId()))
                    .filter(m -> m.getStatus() == null || m.getStatus() == 1)
                    .toList();
            if (!CollectionUtils.isEmpty(children)) {
                if (children.size() > 5) {
                    throw new BusinessException("二级菜单最多5个");
                }
                List<Map<String, Object>> sub = new ArrayList<>();
                for (SysWechatMenu child : children) {
                    sub.add(buildButton(child));
                }
                Map<String, Object> parent = new HashMap<>();
                parent.put("name", item.getName());
                parent.put("sub_button", sub);
                buttons.add(parent);
            } else {
                buttons.add(buildButton(item));
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("button", buttons);
        return result;
    }

    private Map<String, Object> buildButton(SysWechatMenu menu) {
        String type = menu.getMenuType() == null ? "click" : menu.getMenuType();
        Map<String, Object> button = new HashMap<>();
        button.put("name", menu.getName());
        switch (type) {
            case "click" -> {
                if (!StringUtils.hasText(menu.getMenuKey())) {
                    throw new BusinessException("菜单「" + menu.getName() + "」缺少key");
                }
                button.put("type", "click");
                button.put("key", menu.getMenuKey());
            }
            case "view" -> {
                if (!StringUtils.hasText(menu.getUrl())) {
                    throw new BusinessException("菜单「" + menu.getName() + "」缺少跳转地址");
                }
                button.put("type", "view");
                button.put("url", menu.getUrl());
            }
            case "miniprogram" -> {
                if (!StringUtils.hasText(menu.getUrl()) || !StringUtils.hasText(menu.getAppId())
                        || !StringUtils.hasText(menu.getPagePath())) {
                    throw new BusinessException("小程序菜单缺少url/appid/pagepath");
                }
                button.put("type", "miniprogram");
                button.put("url", menu.getUrl());
                button.put("appid", menu.getAppId());
                button.put("pagepath", menu.getPagePath());
            }
            case "media_id" -> {
                button.put("type", "media_id");
                button.put("media_id", menu.getMediaId());
            }
            case "article_id" -> {
                button.put("type", "article_id");
                button.put("article_id", menu.getArticleId());
            }
            default -> throw new BusinessException("不支持的菜单类型: " + type);
        }
        return button;
    }
}
