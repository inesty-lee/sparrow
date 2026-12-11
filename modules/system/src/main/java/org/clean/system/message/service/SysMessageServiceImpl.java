package org.clean.system.message.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.message.dto.MessageSendDTO;
import org.clean.system.message.entity.SysMessage;
import org.clean.system.message.entity.SysMessageReceiver;
import org.clean.system.message.enums.MessageTypeEnum;
import org.clean.system.message.mapper.SysMessageMapper;
import org.clean.system.message.mapper.SysMessageReceiverMapper;
import org.clean.system.message.query.MessagePageQuery;
import org.clean.system.message.vo.MessageVO;
import org.clean.system.sse.SsePushService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysMessageServiceImpl implements SysMessageService {

    private final SysMessageMapper messageMapper;
    private final SysMessageReceiverMapper receiverMapper;
    private final SysUserMapper userMapper;
    private final SsePushService ssePushService;

    private static final int READ_STATUS_UNREAD = 0;
    private static final int READ_STATUS_READ = 1;

    @Override
    public Page<MessageVO> pageMessage(Page<SysMessageReceiver> page, MessagePageQuery query) {
        Long userId = getCurrentUserId();

        QueryWrapper receiverWrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getReceiverId).eq(userId)
                .orderBy(SysMessageReceiver::getCreateTime, false)
                .orderBy(SysMessageReceiver::getId, false);

        if (query.getReadStatus() != null) {
            receiverWrapper.and(SysMessageReceiver::getReadStatus).eq(query.getReadStatus());
        }

        Page<SysMessageReceiver> receiverPage = receiverMapper.paginate(page, receiverWrapper);

        if (CollectionUtils.isEmpty(receiverPage.getRecords())) {
            Page<MessageVO> voPage = new Page<>();
            voPage.setPageNumber(receiverPage.getPageNumber());
            voPage.setPageSize(receiverPage.getPageSize());
            voPage.setTotalRow(receiverPage.getTotalRow());
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }

        List<Long> messageIds = receiverPage.getRecords().stream()
                .map(SysMessageReceiver::getMessageId)
                .collect(Collectors.toList());

        Map<Long, SysMessageReceiver> receiverMap = receiverPage.getRecords().stream()
                .collect(Collectors.toMap(SysMessageReceiver::getMessageId, r -> r));

        QueryWrapper messageWrapper = QueryWrapper.create()
                .where(SysMessage::getId).in(messageIds);

        if (StringUtils.hasText(query.getTitle())) {
            messageWrapper.and(SysMessage::getTitle).like(query.getTitle());
        }
        if (query.getType() != null) {
            messageWrapper.and(SysMessage::getType).eq(query.getType());
        }

        List<SysMessage> messages = messageMapper.selectListByQuery(messageWrapper);

        Map<Long, SysMessage> messageMap = messages.stream()
                .collect(Collectors.toMap(SysMessage::getId, m -> m));

        List<MessageVO> voList = new ArrayList<>();
        for (SysMessageReceiver receiver : receiverPage.getRecords()) {
            SysMessage message = messageMap.get(receiver.getMessageId());
            if (message != null) {
                MessageVO vo = toVO(message, receiver);
                if (vo != null) {
                    voList.add(vo);
                }
            }
        }

        Page<MessageVO> voPage = new Page<>();
        voPage.setPageNumber(receiverPage.getPageNumber());
        voPage.setPageSize(receiverPage.getPageSize());
        voPage.setTotalRow(receiverPage.getTotalRow());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<MessageVO> getUnreadMessages() {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getReceiverId).eq(userId)
                .and(SysMessageReceiver::getReadStatus).eq(READ_STATUS_UNREAD)
                .orderBy(SysMessageReceiver::getCreateTime, false)
                .orderBy(SysMessageReceiver::getId, false)
                .limit(10);

        List<SysMessageReceiver> receivers = receiverMapper.selectListByQuery(wrapper);

        if (CollectionUtils.isEmpty(receivers)) {
            return new ArrayList<>();
        }

        List<Long> messageIds = receivers.stream()
                .map(SysMessageReceiver::getMessageId)
                .collect(Collectors.toList());

        List<SysMessage> messages = messageMapper.selectListByIds(messageIds);
        Map<Long, SysMessage> messageMap = messages.stream()
                .collect(Collectors.toMap(SysMessage::getId, m -> m));

        return receivers.stream()
                .map(receiver -> {
                    SysMessage message = messageMap.get(receiver.getMessageId());
                    return message != null ? toVO(message, receiver) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public long getUnreadCount() {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getReceiverId).eq(userId)
                .and(SysMessageReceiver::getReadStatus).eq(READ_STATUS_UNREAD);

        return receiverMapper.selectCountByQuery(wrapper);
    }

    @Override
    public MessageVO getDetail(Long id) {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getMessageId).eq(id)
                .and(SysMessageReceiver::getReceiverId).eq(userId);

        SysMessageReceiver receiver = receiverMapper.selectOneByQuery(wrapper);
        if (receiver == null) {
            throw ExceptionUtil.bizException("消息不存在");
        }

        SysMessage message = messageMapper.selectOneById(id);
        if (message == null) {
            throw ExceptionUtil.bizException("消息不存在");
        }

        return toVO(message, receiver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long id) {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getMessageId).eq(id)
                .and(SysMessageReceiver::getReceiverId).eq(userId);

        SysMessageReceiver receiver = receiverMapper.selectOneByQuery(wrapper);
        if (receiver != null && receiver.getReadStatus() == READ_STATUS_UNREAD) {
            receiver.setReadStatus(READ_STATUS_READ);
            receiver.setReadTime(LocalDateTime.now());
            receiverMapper.update(receiver);
            log.info("标记消息已读：messageId={}, userId={}", id, userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead() {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getReceiverId).eq(userId)
                .and(SysMessageReceiver::getReadStatus).eq(READ_STATUS_UNREAD);

        List<SysMessageReceiver> receivers = receiverMapper.selectListByQuery(wrapper);
        for (SysMessageReceiver receiver : receivers) {
            receiver.setReadStatus(READ_STATUS_READ);
            receiver.setReadTime(LocalDateTime.now());
            receiverMapper.update(receiver);
        }
        log.info("批量标记已读：userId={}, count={}", userId, receivers.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(MessageSendDTO dto) {
        Long senderId = getCurrentUserId();
        Long tenantId = TenantContextHolder.getTenantId();

        SysMessage message = new SysMessage();
        message.setTenantId(tenantId);
        message.setSenderId(senderId);
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setType(dto.getType() != null ? dto.getType() : MessageTypeEnum.BUSINESS);
        message.setBizId(dto.getBizId());
        message.setBizType(dto.getBizType());
        message.setLink(dto.getLink());
        messageMapper.insert(message);

        List<Long> receiverIds = dto.getReceiverIds();
        if (CollectionUtils.isEmpty(receiverIds)) {
            receiverIds = getAllUserIds();
        }

        createReceivers(message, receiverIds);
        log.info("发送消息成功：title={}, receiverCount={}", message.getTitle(), receiverIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendSystemNotice(String title, String content) {
        Long tenantId = TenantContextHolder.getTenantId();

        SysMessage message = new SysMessage();
        message.setTenantId(tenantId);
        message.setSenderId(0L);
        message.setTitle(title);
        message.setContent(content);
        message.setType(MessageTypeEnum.SYSTEM);
        messageMapper.insert(message);

        List<Long> allUserIds = getAllUserIds();
        createReceivers(message, allUserIds);
        log.info("发送系统通知成功：title={}, receiverCount={}", title, allUserIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendToUser(Long userId, String title, String content) {
        sendToUsers(List.of(userId), title, content);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendToUsers(List<Long> userIds, String title, String content) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }

        Long senderId = getCurrentUserId();
        Long tenantId = TenantContextHolder.getTenantId();

        SysMessage message = new SysMessage();
        message.setTenantId(tenantId);
        message.setSenderId(senderId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(MessageTypeEnum.BUSINESS);
        messageMapper.insert(message);

        createReceivers(message, userIds);
        log.info("发送消息给指定用户成功：title={}, receiverCount={}", title, userIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        Long userId = getCurrentUserId();

        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysMessageReceiver::getMessageId).eq(id)
                .and(SysMessageReceiver::getReceiverId).eq(userId);

        receiverMapper.deleteByQuery(wrapper);
        log.info("删除消息接收记录：messageId={}, userId={}", id, userId);
    }

    @Override
    public Page<MessageVO> pageManageMessage(Page<SysMessage> page, MessagePageQuery query) {
        QueryWrapper wrapper = QueryWrapper.create()
                .orderBy(SysMessage::getCreateTime, false)
                .orderBy(SysMessage::getId, false);

        if (StringUtils.hasText(query.getTitle())) {
            wrapper.and(SysMessage::getTitle).like(query.getTitle());
        }
        if (query.getType() != null) {
            wrapper.and(SysMessage::getType).eq(query.getType());
        }

        Page<SysMessage> result = messageMapper.paginate(page, wrapper);

        List<Long> senderIds = result.getRecords().stream()
                .map(SysMessage::getSenderId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> senderNameMap = new java.util.HashMap<>();
        if (!CollectionUtils.isEmpty(senderIds)) {
            List<SysUser> senders = userMapper.selectListByIds(senderIds);
            senderNameMap = senders.stream()
                    .collect(Collectors.toMap(SysUser::getId, SysUser::getNickname, (a, b) -> a));
        }

        Map<Long, String> finalSenderNameMap = senderNameMap;
        List<MessageVO> voList = result.getRecords().stream()
                .map(msg -> {
                    MessageVO vo = new MessageVO();
                    vo.setId(msg.getId());
                    vo.setTitle(msg.getTitle());
                    vo.setContent(msg.getContent());
                    vo.setType(msg.getType());
                    vo.setTypeDesc(msg.getType() != null ? msg.getType().getDesc() : null);
                    vo.setLink(msg.getLink());
                    vo.setCtime(msg.getCreateTime());
                    vo.setRemark(msg.getContent() != null && msg.getContent().length() > 50
                            ? msg.getContent().substring(0, 50) + "..."
                            : msg.getContent());
                    if (msg.getSenderId() != null && msg.getSenderId() > 0) {
                        vo.setSenderName(finalSenderNameMap.getOrDefault(msg.getSenderId(), "系统"));
                    } else {
                        vo.setSenderName("系统");
                    }
                    return vo;
                })
                .collect(Collectors.toList());

        Page<MessageVO> voPage = new Page<>();
        voPage.setPageNumber(result.getPageNumber());
        voPage.setPageSize(result.getPageSize());
        voPage.setTotalRow(result.getTotalRow());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessageById(Long id) {
        receiverMapper.deleteByQuery(
                QueryWrapper.create().eq(SysMessageReceiver::getMessageId, id)
        );
        messageMapper.deleteById(id);
        log.info("删除消息：messageId={}", id);
    }

    private void createReceivers(SysMessage message, List<Long> userIds) {
        LocalDateTime now = LocalDateTime.now();
        for (Long userId : userIds) {
            SysMessageReceiver receiver = new SysMessageReceiver();
            receiver.setTenantId(message.getTenantId());
            receiver.setMessageId(message.getId());
            receiver.setReceiverId(userId);
            receiver.setReadStatus(READ_STATUS_UNREAD);
            receiver.setCreateTime(now);
            receiver.setUpdateTime(now);
            receiverMapper.insert(receiver);
            // 实时推送（用户离线时静默忽略，消息已落库可在消息中心查看）
            ssePushService.pushToUser(userId, "message",
                    java.util.Map.of("id", String.valueOf(message.getId()),
                            "title", message.getTitle() == null ? "" : message.getTitle(),
                            "content", message.getContent() == null ? "" : message.getContent()));
        }
    }

    private List<Long> getAllUserIds() {
        QueryWrapper wrapper = QueryWrapper.create()
                .select(SysUser::getId);
        List<SysUser> users = userMapper.selectListByQuery(wrapper);
        return users.stream()
                .map(SysUser::getId)
                .collect(Collectors.toList());
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }

    private MessageVO toVO(SysMessage message, SysMessageReceiver receiver) {
        MessageVO vo = new MessageVO();
        vo.setId(message.getId());
        vo.setReceiverRecordId(receiver.getId());
        vo.setTitle(message.getTitle());
        vo.setContent(message.getContent());
        vo.setType(message.getType());
        vo.setTypeDesc(message.getType() != null ? message.getType().getDesc() : null);
        vo.setReadStatus(receiver.getReadStatus());
        vo.setReadStatusDesc(receiver.getReadStatus() == READ_STATUS_READ ? "已读" : "未读");
        vo.setReadTime(receiver.getReadTime());
        vo.setLink(message.getLink());
        vo.setCtime(message.getCreateTime());
        vo.setRemark(message.getContent() != null && message.getContent().length() > 50
                ? message.getContent().substring(0, 50) + "..."
                : message.getContent());
        return vo;
    }
}
