package org.clean.system.message.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.message.dto.MessageSendDTO;
import org.clean.system.message.entity.SysMessage;
import org.clean.system.message.entity.SysMessageReceiver;
import org.clean.system.message.query.MessagePageQuery;
import org.clean.system.message.vo.MessageVO;

import java.util.List;

public interface SysMessageService {

    Page<MessageVO> pageMessage(Page<SysMessageReceiver> page, MessagePageQuery query);

    List<MessageVO> getUnreadMessages();

    long getUnreadCount();

    MessageVO getDetail(Long id);

    void markRead(Long id);

    void markAllRead();

    void sendMessage(MessageSendDTO dto);

    void sendSystemNotice(String title, String content);

    void sendToUser(Long userId, String title, String content);

    void sendToUsers(List<Long> userIds, String title, String content);

    void deleteMessage(Long id);

    Page<MessageVO> pageManageMessage(Page<SysMessage> page, MessagePageQuery query);

    void deleteMessageById(Long id);
}
