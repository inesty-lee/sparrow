package org.clean.system.wechat.service;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.mp.bean.comment.WxMpCommentListVo;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatPublishRecord;
import org.clean.system.wechat.mapper.SysWechatPublishRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class WeChatCommentService {

    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;
    private final SysWechatPublishRecordMapper publishRecordMapper;

    public WxMpCommentListVo list(Long accountId, String articleId, Integer begin, Integer count, Integer type) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        int start = begin == null || begin < 0 ? 0 : begin;
        int size = count == null || count <= 0 || count > 50 ? 50 : count;
        int commentType = type == null ? 0 : type;
        return apiClient.listComments(account, record.getMsgDataId(), 0, start, size, commentType);
    }

    public void delete(Long accountId, String articleId, Long userCommentId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.deleteComment(account, record.getMsgDataId(), 0, userCommentId);
    }

    public void reply(Long accountId, String articleId, Long userCommentId, String content) {
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("回复内容不能为空");
        }
        if (content.length() > 300) {
            throw new BusinessException("回复内容不能超过300字");
        }
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.replyComment(account, record.getMsgDataId(), 0, userCommentId, content);
    }

    public void deleteReply(Long accountId, String articleId, Long userCommentId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.deleteCommentReply(account, record.getMsgDataId(), 0, userCommentId);
    }

    public void markElect(Long accountId, String articleId, Long userCommentId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.markCommentElect(account, record.getMsgDataId(), 0, userCommentId);
    }

    public void unmarkElect(Long accountId, String articleId, Long userCommentId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.unmarkCommentElect(account, record.getMsgDataId(), 0, userCommentId);
    }

    public void open(Long accountId, String articleId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.openComments(account, record.getMsgDataId(), 0);
    }

    public void close(Long accountId, String articleId) {
        SysWechatAccount account = accountService.getById(accountId);
        SysWechatPublishRecord record = requireRecord(accountId, articleId);
        apiClient.closeComments(account, record.getMsgDataId(), 0);
    }

    private SysWechatPublishRecord requireRecord(Long accountId, String articleId) {
        if (accountId == null || !StringUtils.hasText(articleId)) {
            throw new BusinessException("参数不完整");
        }
        SysWechatPublishRecord record = publishRecordMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysWechatPublishRecord::getAccountId, accountId)
                .eq(SysWechatPublishRecord::getArticleId, articleId)
                .orderBy(SysWechatPublishRecord::getCreateTime, false)
                .limit(1));
        if (record == null || !StringUtils.hasText(record.getMsgDataId())) {
            throw new BusinessException("该文章缺少 msg_data_id，无法管理评论。请重新发布文章后再试");
        }
        return record;
    }
}
