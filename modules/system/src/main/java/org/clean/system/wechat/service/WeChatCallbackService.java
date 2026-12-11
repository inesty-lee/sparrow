package org.clean.system.wechat.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutNewsMessage;
import me.chanjar.weixin.mp.builder.outxml.NewsBuilder;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatAutoReply;
import org.clean.system.wechat.entity.SysWechatMessageLog;
import org.clean.system.wechat.mapper.SysWechatMessageLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatCallbackService {

    private final WeChatAccountService accountService;
    private final WeChatAutoReplyService autoReplyService;
    private final WeChatClientFactory clientFactory;
    private final SysWechatMessageLogMapper messageLogMapper;

    public String verify(Long accountId, String signature, String timestamp, String nonce, String echostr) {
        SysWechatAccount account = accountService.getById(accountId);
        if (!StringUtils.hasText(account.getToken())) {
            return null;
        }
        WxMpService mpService = clientFactory.getMpService(account);
        return mpService.checkSignature(timestamp, nonce, signature) ? echostr : null;
    }

    public String handle(Long accountId, String xml, String signature, String timestamp, String nonce,
                         String encryptType, String msgSignature) {
        SysWechatAccount account = accountService.getById(accountId);
        WxMpService mpService = clientFactory.getMpService(account);
        WxMpConfigStorage configStorage = mpService.getWxMpConfigStorage();
        boolean encrypted = "aes".equalsIgnoreCase(encryptType);

        WxMpXmlMessage message;
        try {
            if (encrypted) {
                message = WxMpXmlMessage.fromEncryptedXml(xml, configStorage, timestamp, nonce, msgSignature);
            } else {
                // 明文模式校验签名，防止伪造回调
                if (!mpService.checkSignature(timestamp, nonce, signature)) {
                    log.warn("微信回调signature校验失败, accountId={}", accountId);
                    return "success";
                }
                message = WxMpXmlMessage.fromXml(xml);
            }
        } catch (Exception e) {
            log.warn("解析微信回调消息失败, accountId={}", accountId, e);
            return "success";
        }

        String fromUser = message.getFromUser();
        String toUser = message.getToUser();
        String msgType = message.getMsgType();
        String event = message.getEvent();
        String content = message.getContent();

        saveLog(accountId, fromUser, "callback", xml, 1, null, xml);

        boolean subscribe = "event".equalsIgnoreCase(msgType) && "subscribe".equalsIgnoreCase(event);
        if (!subscribe && !"text".equalsIgnoreCase(msgType)) {
            return "success";
        }
        SysWechatAutoReply reply = autoReplyService.findReply(accountId, content, subscribe);
        if (reply == null) {
            return "success";
        }

        WxMpXmlOutMessage replyMessage = buildReply(reply, fromUser, toUser);
        return encrypted ? replyMessage.toEncryptedXml(configStorage) : replyMessage.toXml();
    }

    private WxMpXmlOutMessage buildReply(SysWechatAutoReply reply, String fromUser, String toUser) {
        String replyType = reply.getReplyType() == null ? "text" : reply.getReplyType();
        return switch (replyType) {
            case "image" -> WxMpXmlOutMessage.IMAGE()
                    .mediaId(reply.getMediaId())
                    .fromUser(toUser)
                    .toUser(fromUser)
                    .build();
            case "news" -> buildNewsReply(reply.getContent(), fromUser, toUser);
            default -> WxMpXmlOutMessage.TEXT()
                    .content(reply.getContent())
                    .fromUser(toUser)
                    .toUser(fromUser)
                    .build();
        };
    }

    private WxMpXmlOutMessage buildNewsReply(String content, String fromUser, String toUser) {
        NewsBuilder builder = WxMpXmlOutMessage.NEWS()
                .fromUser(toUser)
                .toUser(fromUser);
        JSONArray articles = JSONArray.parseArray(content);
        for (int i = 0; i < articles.size(); i++) {
            JSONObject article = articles.getJSONObject(i);
            WxMpXmlOutNewsMessage.Item item = new WxMpXmlOutNewsMessage.Item();
            item.setTitle(article.getString("title"));
            item.setDescription(article.getString("description"));
            item.setPicUrl(article.getString("picUrl"));
            item.setUrl(article.getString("url"));
            builder.addArticle(item);
        }
        return builder.build();
    }

    private void saveLog(Long accountId, String openId, String msgType, String content,
                         Integer status, String errorMsg, String response) {
        try {
            SysWechatMessageLog log = new SysWechatMessageLog();
            log.setAccountId(accountId);
            log.setOpenId(openId);
            log.setMsgType(msgType);
            log.setContent(content);
            log.setStatus(status);
            log.setErrorMsg(errorMsg);
            log.setResponse(response);
            log.setSendTime(LocalDateTime.now());
            messageLogMapper.insert(log);
        } catch (Exception e) {
            log.warn("保存微信回调消息记录失败", e);
        }
    }
}
