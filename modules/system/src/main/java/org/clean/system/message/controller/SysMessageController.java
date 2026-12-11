package org.clean.system.message.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.message.entity.SysMessageReceiver;
import org.clean.system.message.query.MessagePageQuery;
import org.clean.system.message.service.SysMessageService;
import org.clean.system.message.vo.MessageVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequiredArgsConstructor
@RequestMapping("message")
@Tag(name = "消息通知管理")
public class SysMessageController {

    private final SysMessageService messageService;

    @GetMapping("page")
    @Operation(summary = "分页查询消息")
    public R<Page<MessageVO>> page(Page<SysMessageReceiver> page, MessagePageQuery query) {
        return R.ok(messageService.pageMessage(page, query));
    }

    @GetMapping("unread")
    @Operation(summary = "获取未读消息列表")
    public R<List<MessageVO>> unread() {
        return R.ok(messageService.getUnreadMessages());
    }

    @GetMapping("unread-count")
    @Operation(summary = "获取未读消息数量")
    public R<Long> unreadCount() {
        return R.ok(messageService.getUnreadCount());
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取消息详情")
    public R<MessageVO> detail(@PathVariable Long id) {
        return R.ok(messageService.getDetail(id));
    }

    @PostMapping("read/{id}")
    @Operation(summary = "标记消息为已读")
    @OperateType.Log(title = "标记消息为已读", operateType = OperateType.UPDATE, module = "system", targetType = "message")
    public R<Void> markRead(@PathVariable Long id) {
        messageService.markRead(id);
        return R.ok();
    }

    @PostMapping("read-all")
    @Operation(summary = "全部标记为已读")
    @OperateType.Log(title = "全部标记为已读", operateType = OperateType.UPDATE, module = "system", targetType = "message")
    public R<Void> markAllRead() {
        messageService.markAllRead();
        return R.ok();
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "删除消息")
    @OperateType.Log(title = "删除消息", operateType = OperateType.DELETE, module = "system", targetType = "message")
    public R<Void> delete(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return R.ok();
    }
}
