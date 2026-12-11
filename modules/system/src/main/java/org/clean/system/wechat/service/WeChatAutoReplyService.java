package org.clean.system.wechat.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.wechat.dto.WeChatAutoReplySaveDTO;
import org.clean.system.wechat.entity.SysWechatAutoReply;
import org.clean.system.wechat.mapper.SysWechatAutoReplyMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeChatAutoReplyService {

    private final SysWechatAutoReplyMapper autoReplyMapper;

    public Page<SysWechatAutoReply> page(Integer pageNumber, Integer pageSize, Long accountId) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysWechatAutoReply::getAccountId, accountId)
                .orderBy(SysWechatAutoReply::getCreateTime, false);
        return autoReplyMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }

    public SysWechatAutoReply save(WeChatAutoReplySaveDTO dto) {
        if (dto.getAccountId() == null || !StringUtils.hasText(dto.getKeyword())) {
            throw new BusinessException("微信应用和关键词不能为空");
        }
        SysWechatAutoReply reply = BeanExUtils.convert(dto, SysWechatAutoReply.class);
        if (reply.getMatchType() == null) {
            reply.setMatchType("contains");
        }
        if (reply.getReplyType() == null) {
            reply.setReplyType("text");
        }
        if (reply.getStatus() == null) {
            reply.setStatus(1);
        }
        if (reply.getId() == null) {
            autoReplyMapper.insert(reply);
        } else {
            SysWechatAutoReply old = autoReplyMapper.selectOneById(reply.getId());
            if (old == null) {
                throw new BusinessException("自动回复规则不存在");
            }
            // 乐观锁更新必须携带数据库中的版本号
            reply.setVersion(old.getVersion());
            autoReplyMapper.update(reply);
        }
        return reply;
    }

    public void delete(Long id) {
        autoReplyMapper.deleteById(id);
    }

    /**
     * 查找匹配的自动回复规则。
     *
     * @param subscribe true 表示关注事件，使用 subscribe 关键词
     */
    public SysWechatAutoReply findReply(Long accountId, String keyword, boolean subscribe) {
        List<SysWechatAutoReply> list = autoReplyMapper.selectListByQuery(QueryWrapper.create()
                .eq(SysWechatAutoReply::getAccountId, accountId)
                .eq(SysWechatAutoReply::getStatus, 1)
                .orderBy(SysWechatAutoReply::getCreateTime, true));
        String content = subscribe ? "subscribe" : (keyword == null ? "" : keyword);
        for (SysWechatAutoReply reply : list) {
            String rule = reply.getKeyword();
            if (!StringUtils.hasText(rule)) {
                continue;
            }
            if ("exact".equalsIgnoreCase(reply.getMatchType())) {
                if (rule.equalsIgnoreCase(content)) {
                    return reply;
                }
            } else if (content.contains(rule)) {
                return reply;
            }
        }
        return null;
    }
}
