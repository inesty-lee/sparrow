package org.clean.system.message.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.message.dto.MessageSendDTO;
import org.clean.system.message.entity.SysMessage;
import org.clean.system.message.query.MessagePageQuery;
import org.clean.system.message.service.SysMessageService;
import org.clean.system.message.vo.MessageVO;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequiredArgsConstructor
@RequestMapping("message/manage")
@Tag(name = "消息发布管理")
public class SysMessageManageController {

    private final SysMessageService messageService;

    @GetMapping("page")
    @Operation(summary = "分页查询消息列表")
    public R<Page<MessageVO>> page(Page<SysMessage> page, MessagePageQuery query) {
        return R.ok(messageService.pageManageMessage(page, query));
    }

    @PostMapping("send")
    @SaCheckPermission("system:message:send")
    @Operation(summary = "发送消息")
    @OperateType.Log(title = "发送消息", operateType = OperateType.INSERT, module = "system", targetType = "message")
    public R<Void> send(@RequestBody MessageSendDTO dto) {
        messageService.sendMessage(dto);
        return R.ok();
    }

    @PostMapping("send-notice")
    @SaCheckPermission("system:message:send")
    @Operation(summary = "发送系统通知给所有用户")
    @OperateType.Log(title = "发送系统通知给所有用户", operateType = OperateType.INSERT, module = "system", targetType = "message")
    public R<Void> sendNotice(@RequestBody MessageSendDTO dto) {
        messageService.sendSystemNotice(dto.getTitle(), dto.getContent());
        return R.ok();
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:message:delete")
    @Operation(summary = "删除消息")
    @OperateType.Log(title = "删除消息", operateType = OperateType.DELETE, module = "system", targetType = "message")
    public R<Void> delete(@PathVariable Long id) {
        messageService.deleteMessageById(id);
        return R.ok();
    }
}
