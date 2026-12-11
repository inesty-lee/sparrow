package org.clean.system.wechat.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.builder.kefu.NewsBuilder;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.dto.WeChatCustomerMessageDTO;
import org.clean.system.wechat.dto.WeChatTemplateMessageDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatMessageLog;
import org.clean.system.wechat.mapper.SysWechatMessageLogMapper;
import org.clean.system.wechat.vo.WeChatTemplateVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatMessageService {

    private static final Pattern TEMPLATE_PLACEHOLDER = Pattern.compile("\\{\\{\\s*([\\w.]+?)\\.DATA\\s*\\}\\}");

    private final SysWechatMessageLogMapper messageLogMapper;
    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public List<WeChatTemplateVO> listTemplates(Long accountId) {
        if (accountId == null) {
            throw new BusinessException("账号不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        List<WxMpTemplate> list = apiClient.listTemplates(account);
        return list == null ? List.of() : list.stream().map(this::toTemplateVO).toList();
    }

    public String addTemplate(Long accountId, String templateIdShort) {
        if (accountId == null || !StringUtils.hasText(templateIdShort)) {
            throw new BusinessException("账号、模板编号不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        return apiClient.addTemplate(account, templateIdShort.trim());
    }

    public void deleteTemplate(Long accountId, String templateId) {
        if (accountId == null || !StringUtils.hasText(templateId)) {
            throw new BusinessException("账号、模板ID不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        apiClient.deleteTemplate(account, templateId.trim());
    }

    private WeChatTemplateVO toTemplateVO(WxMpTemplate template) {
        WeChatTemplateVO vo = new WeChatTemplateVO();
        vo.setTemplateId(template.getTemplateId());
        vo.setTitle(template.getTitle());
        vo.setContent(template.getContent());
        vo.setExample(template.getExample());
        vo.setPrimaryIndustry(template.getPrimaryIndustry());
        vo.setDeputyIndustry(template.getDeputyIndustry());
        vo.setFields(parseFields(template.getContent(), template.getExample()));
        return vo;
    }

    /**
     * 从模板内容中解析 {{key.DATA}} 占位符，并按行匹配示例值。
     */
    private List<WeChatTemplateVO.Field> parseFields(String content, String example) {
        List<WeChatTemplateVO.Field> fields = new ArrayList<>();
        if (!StringUtils.hasText(content)) {
            return fields;
        }
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        Matcher matcher = TEMPLATE_PLACEHOLDER.matcher(content);
        while (matcher.find()) {
            keys.add(matcher.group(1));
        }
        String[] exampleLines = StringUtils.hasText(example) ? example.split("\\r?\\n") : new String[0];
        int index = 0;
        for (String key : keys) {
            WeChatTemplateVO.Field field = new WeChatTemplateVO.Field();
            field.setKey(key);
            if (index < exampleLines.length) {
                field.setExample(exampleLines[index].trim());
            }
            fields.add(field);
            index++;
        }
        return fields;
    }

    public JSONObject sendTemplate(WeChatTemplateMessageDTO dto) {
        if (dto.getAccountId() == null || !StringUtils.hasText(dto.getTemplateId())) {
            throw new BusinessException("账号、模板ID不能为空");
        }
        List<String> recipients = recipients(dto.getOpenIds(), dto.getOpenId());
        if (recipients.isEmpty()) {
            throw new BusinessException("请选择接收人");
        }
        SysWechatAccount account = accountService.getById(dto.getAccountId());

        JSONArray failures = new JSONArray();
        int success = 0;
        for (String openId : recipients) {
            WxMpTemplateMessage message = WxMpTemplateMessage.builder()
                    .toUser(openId)
                    .templateId(dto.getTemplateId())
                    .url(StringUtils.hasText(dto.getUrl()) ? dto.getUrl() : null)
                    .clientMsgId(StringUtils.hasText(dto.getClientMsgId()) ? dto.getClientMsgId() : null)
                    .build();
            if (dto.getData() != null) {
                dto.getData().forEach((key, value) ->
                        message.addData(new WxMpTemplateData(key, extractTemplateValue(value))));
            }

            SysWechatMessageLog messageLog = new SysWechatMessageLog();
            messageLog.setAccountId(dto.getAccountId());
            messageLog.setOpenId(openId);
            messageLog.setMsgType("template");
            messageLog.setTemplateId(dto.getTemplateId());
            messageLog.setContent(message.toJson());
            messageLog.setSendTime(LocalDateTime.now());
            try {
                String msgId = apiClient.sendTemplateMessage(account, message);
                JSONObject response = new JSONObject();
                response.put("msgid", msgId);
                messageLog.setStatus(1);
                messageLog.setResponse(response.toJSONString());
                success++;
            } catch (Exception e) {
                messageLog.setStatus(0);
                messageLog.setErrorMsg(e.getMessage());
                JSONObject failure = new JSONObject();
                failure.put("openId", openId);
                failure.put("message", e.getMessage());
                failures.add(failure);
            }
            messageLogMapper.insert(messageLog);
        }
        return sendResult(recipients.size(), success, failures);
    }

    public JSONObject sendCustomer(WeChatCustomerMessageDTO dto) {
        if (dto.getAccountId() == null || !StringUtils.hasText(dto.getMsgType())) {
            throw new BusinessException("账号、消息类型不能为空");
        }
        List<String> recipients = recipients(dto.getOpenIds(), dto.getOpenId());
        if (recipients.isEmpty()) {
            throw new BusinessException("请选择接收人");
        }
        SysWechatAccount account = accountService.getById(dto.getAccountId());

        JSONArray failures = new JSONArray();
        int success = 0;
        for (String openId : recipients) {
            WxMpKefuMessage message = buildCustomerMessage(dto, openId);

            SysWechatMessageLog messageLog = new SysWechatMessageLog();
            messageLog.setAccountId(dto.getAccountId());
            messageLog.setOpenId(openId);
            messageLog.setMsgType("customer");
            messageLog.setContent(message.toJson());
            messageLog.setSendTime(LocalDateTime.now());
            try {
                JSONObject response = apiClient.sendCustomerMessage(account, message);
                messageLog.setStatus(1);
                messageLog.setResponse(response.toJSONString());
                success++;
            } catch (Exception e) {
                messageLog.setStatus(0);
                messageLog.setErrorMsg(e.getMessage());
                JSONObject failure = new JSONObject();
                failure.put("openId", openId);
                failure.put("message", e.getMessage());
                failures.add(failure);
            }
            messageLogMapper.insert(messageLog);
        }
        return sendResult(recipients.size(), success, failures);
    }

    private JSONObject sendResult(int total, int success, JSONArray failures) {
        JSONObject result = new JSONObject();
        result.put("total", total);
        result.put("success", success);
        result.put("failed", failures.size());
        result.put("failures", failures);
        return result;
    }

    private List<String> recipients(List<String> openIds, String openId) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        if (openIds != null) {
            openIds.stream().filter(StringUtils::hasText).map(String::trim).forEach(result::add);
        }
        if (StringUtils.hasText(openId)) {
            result.add(openId.trim());
        }
        return new ArrayList<>(result);
    }

    private WxMpKefuMessage buildCustomerMessage(WeChatCustomerMessageDTO dto, String openId) {
        return switch (dto.getMsgType()) {
            case "text" -> WxMpKefuMessage.TEXT()
                    .toUser(openId)
                    .content(dto.getContent() == null ? "" : dto.getContent())
                    .build();
            case "image" -> WxMpKefuMessage.IMAGE()
                    .toUser(openId)
                    .mediaId(dto.getMediaId())
                    .build();
            case "voice" -> WxMpKefuMessage.VOICE()
                    .toUser(openId)
                    .mediaId(dto.getMediaId())
                    .build();
            case "video" -> WxMpKefuMessage.VIDEO()
                    .toUser(openId)
                    .mediaId(dto.getMediaId())
                    .title(extraValue(dto, "title"))
                    .description(extraValue(dto, "description"))
                    .build();
            case "news" -> {
                NewsBuilder builder = WxMpKefuMessage.NEWS().toUser(openId);
                Object articles = dto.getExtra() == null ? null : dto.getExtra().get("articles");
                if (articles instanceof List<?> list) {
                    for (Object article : list) {
                        if (article instanceof Map<?, ?> map) {
                            builder.addArticle(new WxMpKefuMessage.WxArticle(
                                    stringValue(map.get("title")),
                                    stringValue(map.get("description")),
                                    stringValue(map.get("url")),
                                    stringValue(map.get("picUrl"))));
                        }
                    }
                }
                yield builder.build();
            }
            default -> throw new BusinessException("不支持的客服消息类型: " + dto.getMsgType());
        };
    }

    private String extraValue(WeChatCustomerMessageDTO dto, String key) {
        return dto.getExtra() == null ? "" : stringValue(dto.getExtra().get(key));
    }

    private String extractTemplateValue(Object value) {
        if (value instanceof Map<?, ?> map && map.containsKey("value")) {
            return stringValue(map.get("value"));
        }
        return stringValue(value);
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    public Page<SysWechatMessageLog> pageLogs(Integer pageNumber, Integer pageSize, Long accountId,
                                              String openId, String msgType) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysWechatMessageLog::getAccountId, accountId)
                .eq(SysWechatMessageLog::getOpenId, openId, StringUtils.hasText(openId))
                .eq(SysWechatMessageLog::getMsgType, msgType, StringUtils.hasText(msgType))
                .orderBy(SysWechatMessageLog::getCreateTime, false);
        return messageLogMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }
}
