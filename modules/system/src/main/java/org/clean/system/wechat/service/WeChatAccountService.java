package org.clean.system.wechat.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.wechat.dto.WeChatAccountSaveDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.mapper.SysWechatAccountMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeChatAccountService {

    private final SysWechatAccountMapper accountMapper;
    private final WeChatClientFactory clientFactory;

    public Page<SysWechatAccount> page(Integer pageNumber, Integer pageSize, String accountName, Integer status) {
        QueryWrapper query = QueryWrapper.create()
                .like(SysWechatAccount::getAccountName, accountName, StringUtils.hasText(accountName))
                .eq(SysWechatAccount::getStatus, status, status != null)
                .orderBy(SysWechatAccount::getCreateTime, false);
        return accountMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }

    public SysWechatAccount getById(Long id) {
        SysWechatAccount account = accountMapper.selectOneById(id);
        if (account == null) {
            throw new BusinessException("微信应用不存在");
        }
        return account;
    }

    public List<SysWechatAccount> listEnabled() {
        return accountMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysWechatAccount::getStatus, 1)
                .orderBy(SysWechatAccount::getCreateTime, true));
    }

    public SysWechatAccount findByAppId(String appId) {
        if (!StringUtils.hasText(appId)) {
            return null;
        }
        return accountMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysWechatAccount::getAppId, appId)
                .eq(SysWechatAccount::getStatus, 1));
    }

    public SysWechatAccount findByAppType(String appType) {
        String type = StringUtils.hasText(appType) ? appType.toUpperCase() : "MP";
        List<SysWechatAccount> list = accountMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysWechatAccount::getAppType, type)
                .eq(SysWechatAccount::getStatus, 1)
                .orderBy(SysWechatAccount::getCreateTime, true));
        return list.isEmpty() ? null : list.get(0);
    }

    public SysWechatAccount save(WeChatAccountSaveDTO dto) {
        SysWechatAccount account = BeanExUtils.convert(dto, SysWechatAccount.class);
        if (!StringUtils.hasText(account.getAppId()) || !StringUtils.hasText(account.getAppSecret())) {
            throw new BusinessException("AppId和AppSecret不能为空");
        }
        normalize(account);
        if (account.getVerified() == null) {
            account.setVerified(1);
        }
        if (account.getStatus() == null) {
            account.setStatus(1);
        }
        long exists = accountMapper.selectCountByQuery(QueryWrapper.create()
                .eq(SysWechatAccount::getAppId, account.getAppId()));
        if (exists > 0) {
            throw new BusinessException("该AppId已存在");
        }
        accountMapper.insert(account);
        return account;
    }

    public SysWechatAccount update(WeChatAccountSaveDTO dto) {
        SysWechatAccount old = getById(dto.getId());
        SysWechatAccount account = BeanExUtils.convert(dto, SysWechatAccount.class);
        if (!StringUtils.hasText(account.getAppSecret())) {
            account.setAppSecret(old.getAppSecret());
        }
        if (!StringUtils.hasText(account.getAppId())) {
            account.setAppId(old.getAppId());
        }
        if (!StringUtils.hasText(account.getAppType())) {
            account.setAppType(old.getAppType());
        }
        normalize(account);
        long exists = accountMapper.selectCountByQuery(QueryWrapper.create()
                .eq(SysWechatAccount::getAppId, account.getAppId())
                .ne(SysWechatAccount::getId, account.getId()));
        if (exists > 0) {
            throw new BusinessException("该AppId已存在");
        }
        // 乐观锁更新必须携带数据库中的版本号
        account.setVersion(old.getVersion());
        accountMapper.update(account);
        // 配置变更后清理 WxJava 客户端缓存
        clientFactory.evict(dto.getId());
        return account;
    }

    public void delete(Long id) {
        getById(id);
        // AppId 是全局唯一键，逻辑删除会占用唯一索引，这里使用物理删除
        accountMapper.physicalDeleteById(id);
        clientFactory.evict(id);
    }

    /**
     * 应用类型决定了账号类型与回调配置的适用范围：
     * 账号类型/Token/EncodingAESKey 仅公众号（MP）需要，小程序和 APP 只用于微信登录。
     */
    private void normalize(SysWechatAccount account) {
        String appType = StringUtils.hasText(account.getAppType())
                ? account.getAppType().toUpperCase() : "MP";
        if (!"MP".equals(appType) && !"MINI_PROGRAM".equals(appType) && !"APP".equals(appType)) {
            throw new BusinessException("不支持的应用类型: " + appType);
        }
        account.setAppType(appType);
        if ("MP".equals(appType)) {
            String accountType = StringUtils.hasText(account.getAccountType())
                    ? account.getAccountType().toUpperCase() : "SERVICE";
            if (!"SERVICE".equals(accountType) && !"SUBSCRIPTION".equals(accountType)) {
                throw new BusinessException("不支持的公众号账号类型: " + accountType);
            }
            account.setAccountType(accountType);
        } else {
            account.setAccountType(null);
            account.setToken(null);
            account.setEncodingAesKey(null);
        }
    }
}
